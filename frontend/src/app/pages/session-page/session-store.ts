import { computed, inject } from '@angular/core';
import { signalStore, patchState, withComputed, withMethods, withState } from '@ngrx/signals';
import { firstValueFrom } from 'rxjs';
import { InternalError } from '@constants/internal-errors';
import { LearningMode, contentTypeOf } from '@enums/learning-mode';
import { SelfEvaluation } from '@enums/self-evaluation';
import { SessionLength } from '@enums/session-length';
import { SessionApi } from '@core/http/session-api';
import { SseStream } from '@core/sse/sse-stream';
import { ConfigService } from '@core/services/config.service';
import { NavigationService } from '@core/services/navigation.service';
import { NotificationService } from '@core/services/notification.service';
import { StreamingAnswerRequest, isStreamingMode } from '@interfaces/answer';
import { Question } from '@interfaces/question';
import { PartialFeedback, parsePartialFeedback } from '@shared/utils/feedback-parser.utils';
import { toPercent } from '@shared/utils/percent.utils';

/** Как часто пересобирается оценка из накопленного потока. */
const FEEDBACK_REFRESH_MS = 60;

/**
 * Что показывает страница сессии.
 */
export enum SessionView {
  PREPARING = 'PREPARING',
  LOADING_QUESTION = 'LOADING_QUESTION',
  QUESTION = 'QUESTION',
  FINISHING = 'FINISHING',
  FAILED = 'FAILED',
}

/**
 * Неизменные параметры сессии. Задаются один раз при входе на страницу.
 */
interface SessionParams {
  sessionId: string;
  mode: LearningMode;
  sessionLength: SessionLength;
}

interface SessionState {
  /** Пока страница не инициализирована, параметров сессии нет. */
  params: SessionParams | null;

  view: SessionView;
  question: Question | null;
  questionNumber: number;
  answeredCount: number;
  feedback: PartialFeedback | null;
  isStreaming: boolean;
  isSubmitting: boolean;
  isSessionCompleted: boolean;
  isStreamInterrupted: boolean;
}

const initialState: SessionState = {
  params: null,
  view: SessionView.PREPARING,
  question: null,
  questionNumber: 0,
  answeredCount: 0,
  feedback: null,
  isStreaming: false,
  isSubmitting: false,
  isSessionCompleted: false,
  isStreamInterrupted: false,
};

export const SessionStore = signalStore(
  withState(initialState),

  withComputed((store, configService = inject(ConfigService)) => ({
    mode: computed(() => store.params()?.mode ?? null),

    /** Тип содержимого сессии; по нему решается, показывать вопрос текстом или кодом. */
    contentType: computed(() => {
      const params = store.params();

      return params === null ? null : contentTypeOf(params.mode);
    }),

    /**
     * Сколько вопросов в сессии - из настроек, полученных с бэкенда.
     */
    maxQuestions: computed(() => {
      const params = store.params();

      return params === null
        ? null
        : configService.maxQuestions(params.sessionLength, contentTypeOf(params.mode));
    }),

    hasAnswers: computed(() => store.answeredCount() > 0),
  })),

  withComputed((store) => ({
    /** Доля пройденного пути в процентах; без известного общего числа шкала пуста. */
    progress: computed(() => {
      const maxQuestions = store.maxQuestions();

      return maxQuestions === null ? 0 : toPercent(store.questionNumber(), maxQuestions);
    }),

    /** Подпись счётчика: общее число известно не всегда. */
    counterLabel: computed(() => {
      const maxQuestions = store.maxQuestions();
      const questionNumber = store.questionNumber();

      return maxQuestions === null ? `${questionNumber}` : `${questionNumber} / ${maxQuestions}`;
    }),
  })),

  withMethods(
    (
      store,
      sessionApi = inject(SessionApi),
      navigationService = inject(NavigationService),
      notificationService = inject(NotificationService),
    ) => {
      let stream: SseStream | null = null;
      let accumulated = '';
      let refreshTimer: ReturnType<typeof setTimeout> | null = null;

      /**
       * Параметры сессии после инициализации. Их отсутствие означает ошибку в порядке вызовов,
       * а не состояние, которое нужно молча обрабатывать.
       */
      function requireParams(): SessionParams {
        const params = store.params();

        if (params === null) {
          throw new Error(InternalError.SESSION_NOT_INITIALIZED);
        }

        return params;
      }

      /**
       * Пересобирает оценку из накопленного текста не чаще заданного интервала:
       * куски приходят десятками, перерисовывать экран на каждый смысла нет.
       */
      function scheduleFeedbackRefresh(): void {
        if (refreshTimer !== null) {
          return;
        }

        refreshTimer = setTimeout(() => {
          refreshTimer = null;
          patchState(store, { feedback: parsePartialFeedback(accumulated) });
        }, FEEDBACK_REFRESH_MS);
      }

      /**
       * Показывает то, что успело прийти. Если не пришло ничего,
       * оценка остаётся пустой - экран вернёт форму ответа вместо пустой рамки.
       */
      function applyFeedbackNow(): void {
        if (refreshTimer !== null) {
          clearTimeout(refreshTimer);
          refreshTimer = null;
        }

        if (accumulated.length > 0) {
          patchState(store, { feedback: parsePartialFeedback(accumulated) });
        }
      }

      function closeStream(): void {
        stream?.close();
        stream = null;
      }

      /**
       * Общий хвост для всех исходов потока: показать пришедшее и снять признаки работы.
       */
      function finishStreaming(): void {
        applyFeedbackNow();
        closeStream();
        patchState(store, { isSubmitting: false, isStreaming: false });
      }

      /**
       * Сессия завершена, если отвечено не меньше, чем в ней вопросов.
       * Нужно при обрыве: завершающее событие не пришло, но ответ на сервере сохранён,
       * а количество вопросов известно из конфигурации.
       */
      function isCompletedAfter(answeredCount: number): boolean {
        const maxQuestions = store.maxQuestions();

        return maxQuestions !== null && answeredCount >= maxQuestions;
      }

      function toAnswerRequest(questionId: string, userAnswer: string): StreamingAnswerRequest {
        const mode = requireParams().mode;

        if (!isStreamingMode(mode)) {
          throw new Error(InternalError.modeWithoutStreaming(mode));
        }

        return { questionId, userAnswer, mode };
      }

      return {
        init(params: SessionParams): void {
          patchState(store, { params });
          void this.prepare();
        },

        /**
         * Готовит вопросы и подхватывает состояние сессии с сервера.
         * Счётчики берутся из ответа, а не начинаются с нуля: после перезагрузки
         * страницы память вкладки пуста, а сервер помнит, сколько уже отвечено.
         */
        async prepare(): Promise<void> {
          patchState(store, { view: SessionView.PREPARING });

          try {
            const session = await firstValueFrom(sessionApi.prepare(requireParams().sessionId));
            const answeredCount = session.totalQuestions;

            patchState(store, {
              answeredCount,
              questionNumber: answeredCount,
              isSessionCompleted: isCompletedAfter(answeredCount),
            });

            await this.loadNextQuestion();
          } catch {
            patchState(store, { view: SessionView.FAILED });
          }
        },

        async loadNextQuestion(): Promise<void> {
          if (store.isSessionCompleted()) {
            await this.finish();
            return;
          }

          patchState(store, {
            view: SessionView.LOADING_QUESTION,
            feedback: null,
            isStreaming: false,
            isStreamInterrupted: false,
            questionNumber: store.questionNumber() + 1,
          });
          accumulated = '';

          try {
            const question = await firstValueFrom(
              sessionApi.nextQuestion(requireParams().sessionId),
            );
            patchState(store, { question, view: SessionView.QUESTION });
          } catch {
            patchState(store, { view: SessionView.FAILED });
          }
        },

        /**
         * Отправляет ответ и показывает оценку по мере её генерации.
         */
        streamAnswer(userAnswer: string): void {
          const question = store.question();

          if (question === null || userAnswer.trim().length === 0) {
            return;
          }

          accumulated = '';
          patchState(store, {
            isSubmitting: true,
            isStreaming: true,
            isStreamInterrupted: false,
            feedback: null,
          });

          stream = sessionApi.streamAnswer(
            requireParams().sessionId,
            toAnswerRequest(question.questionId, userAnswer),
            {
              onChunk: (chunk) => {
                accumulated += chunk;
                scheduleFeedbackRefresh();
              },

              onComplete: (sessionCompleted) => {
                finishStreaming();
                patchState(store, {
                  answeredCount: store.answeredCount() + 1,
                  isSessionCompleted: sessionCompleted,
                });
              },

              /**
               * Ответ не принят и на сервере не сохранён, поэтому пришедшая часть оценки
               * выбрасывается - иначе экран показывал бы засчитанный ответ, которого нет.
               * Возвращается форма с прежним текстом: отправить снова можно одной кнопкой.
               * Поток идёт мимо перехватчика запросов, поэтому уведомление здесь.
               */
              onError: (message) => {
                accumulated = '';
                finishStreaming();
                patchState(store, { feedback: null });
                notificationService.error(message);
              },

              /**
               * Связь оборвалась, но ответ на сервере сохранён - он обрабатывается
               * независимо от доставки. Поэтому ответ засчитан, а завершённость
               * сессии вычисляется по счётчику: события complete не было.
               */
              onInterrupted: () => {
                const answeredCount = store.answeredCount() + 1;

                finishStreaming();
                patchState(store, {
                  answeredCount,
                  isStreamInterrupted: true,
                  isSessionCompleted: isCompletedAfter(answeredCount),
                });
              },
            },
          );
        },

        async submitSelfEvaluation(selfEvaluation: SelfEvaluation): Promise<void> {
          const question = store.question();

          if (question === null) {
            return;
          }

          patchState(store, { isSubmitting: true });

          try {
            const answer = await firstValueFrom(
              sessionApi.submitAnswer(requireParams().sessionId, {
                questionId: question.questionId,
                selfEvaluation,
                mode: LearningMode.FLASHCARD,
              }),
            );

            patchState(store, {
              isSubmitting: false,
              answeredCount: store.answeredCount() + 1,
              isSessionCompleted: answer.sessionCompleted,
            });

            await this.loadNextQuestion();
          } catch {
            patchState(store, { isSubmitting: false });
          }
        },

        async finish(): Promise<void> {
          patchState(store, { view: SessionView.FINISHING });

          try {
            const result = await firstValueFrom(sessionApi.finish(requireParams().sessionId));
            navigationService.goToStats(result.topicName, contentTypeOf(result.mode), result);
          } catch {
            patchState(store, { view: SessionView.QUESTION });
          }
        },

        leave(): void {
          closeStream();
          navigationService.goHome();
        },

        destroy(): void {
          closeStream();

          if (refreshTimer !== null) {
            clearTimeout(refreshTimer);
            refreshTimer = null;
          }
        },
      };
    },
  ),
);
