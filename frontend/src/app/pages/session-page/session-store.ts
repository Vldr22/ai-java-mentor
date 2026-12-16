import {computed, inject} from '@angular/core';
import {signalStore, patchState, withComputed, withMethods, withState} from '@ngrx/signals';
import {firstValueFrom} from 'rxjs';
import {InternalError} from '@constants/internal-errors';
import {LearningMode, contentTypeOf} from '@enums/learning-mode';
import {SelfEvaluation} from '@enums/self-evaluation';
import {SessionLength} from '@enums/session-length';
import {SessionStatus} from '@enums/session-status';
import {SessionApi} from '@core/http/session-api';
import {SseStream} from '@core/sse/sse-stream';
import {ConfigService} from '@core/services/config.service';
import {NavigationService} from '@core/services/navigation.service';
import {NotificationService} from '@core/services/notification.service';
import {StreamingAnswerRequest, isStreamingMode} from '@interfaces/answer';
import {Question} from '@interfaces/question';
import {Session} from '@interfaces/session';
import {PartialFeedback, parsePartialFeedback} from '@shared/utils/feedback-parser.utils';
import {toPercent} from '@shared/utils/percent.utils';

/** Как часто пересобирается оценка из накопленного потока. */
const FEEDBACK_REFRESH_MS = 60;

/** Как часто опрашивается сервер, пока он дозаписывает ответ после обрыва. */
const PROGRESS_SYNC_INTERVAL_MS = 3000;

/** Потолок ожидания - серверный таймаут SSE: дольше генерация не длится. */
const PROGRESS_SYNC_TIMEOUT_MS = 180_000;

/**
 * Что показывает страница сессии.
 */
export enum SessionView {
  PREPARING = 'PREPARING',
  RESTORING = 'RESTORING',
  LOADING_QUESTION = 'LOADING_QUESTION',
  QUESTION = 'QUESTION',
  FINISHING = 'FINISHING',
  FAILED = 'FAILED',
}

interface SessionState {
  /** Пока страница не инициализирована, идентификатора сессии нет. */
  sessionId: string | null;

  /** Режим и длина приходят из ответа сервера, а не из состояния перехода. */
  mode: LearningMode | null;
  sessionLength: SessionLength | null;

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
  sessionId: null,
  mode: null,
  sessionLength: null,
  view: SessionView.RESTORING,
  question: null,
  questionNumber: 0,
  answeredCount: 0,
  feedback: null,
  isStreaming: false,
  isSubmitting: false,
  isSessionCompleted: false,
  isStreamInterrupted: false,
};

function delay(ms: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

export const SessionStore = signalStore(
  withState(initialState),

  withComputed((store, configService = inject(ConfigService)) => ({
    /** Тип содержимого сессии; по нему решается, показывать вопрос текстом или кодом. */
    contentType: computed(() => {
      const mode = store.mode();

      return mode === null ? null : contentTypeOf(mode);
    }),

    /**
     * Сколько вопросов в сессии - из настроек, полученных с бэкенда.
     */
    maxQuestions: computed(() => {
      const mode = store.mode();
      const sessionLength = store.sessionLength();

      return mode === null || sessionLength === null
        ? null
        : configService.maxQuestions(sessionLength, contentTypeOf(mode));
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
      let progressSync: Promise<Session> | null = null;
      let destroyed = false;

      /**
       * Идентификатор после инициализации. Его отсутствие означает ошибку в порядке вызовов,
       * а не состояние, которое нужно молча обрабатывать.
       */
      function requireSessionId(): string {
        const sessionId = store.sessionId();

        if (sessionId === null) {
          throw new Error(InternalError.SESSION_NOT_INITIALIZED);
        }

        return sessionId;
      }

      function requireMode(): LearningMode {
        const mode = store.mode();

        if (mode === null) {
          throw new Error(InternalError.SESSION_NOT_INITIALIZED);
        }

        return mode;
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
          patchState(store, {feedback: parsePartialFeedback(accumulated)});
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
          patchState(store, {feedback: parsePartialFeedback(accumulated)});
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
        patchState(store, {isSubmitting: false, isStreaming: false});
      }

      /**
       * Сессия завершена, если отвечено не меньше, чем в ней вопросов.
       */
      function isCompletedAfter(answeredCount: number): boolean {
        const maxQuestions = store.maxQuestions();

        return maxQuestions !== null && answeredCount >= maxQuestions;
      }

      /**
       * Параметры и прогресс - из ответа сервера, единственного источника истины.
       */
      function applySession(session: Session): void {
        patchState(store, {
          mode: session.mode,
          sessionLength: session.sessionLength,
          answeredCount: session.totalQuestions,
          questionNumber: session.totalQuestions,
        });
        patchState(store, {isSessionCompleted: isCompletedAfter(session.totalQuestions)});
      }

      /**
       * После обрыва ответ может ещё обрабатываться на сервере - следующий вопрос
       * запрашивается только после того, как прогресс сойдётся с серверным.
       */
      async function awaitProgressSync(): Promise<void> {
        if (progressSync !== null) {
          const sync = progressSync;
          progressSync = null;
          await sync;
        }
      }

      function toAnswerRequest(questionId: string, userAnswer: string): StreamingAnswerRequest {
        const mode = requireMode();

        if (!isStreamingMode(mode)) {
          throw new Error(InternalError.modeWithoutStreaming(mode));
        }

        return {questionId, userAnswer, mode};
      }

      return {
        init(sessionId: string): void {
          patchState(store, {sessionId});
          void this.restore();
        },

        /**
         * Восстанавливает сессию с сервера: статус решает, что делать дальше.
         * Состояние перехода больше не нужно - новая вкладка или прямая ссылка
         * открывают ту же сессию.
         */
        async restore(): Promise<void> {
          patchState(store, {view: SessionView.RESTORING});

          try {
            const session = await firstValueFrom(sessionApi.get(requireSessionId()));
            applySession(session);

            switch (session.status) {
              case SessionStatus.CREATED:
                await this.prepare();
                break;

              case SessionStatus.ACTIVE:
                await this.loadNextQuestion();
                break;

              case SessionStatus.PROCESSING: {
                const current = await this.syncProgress();

                if (current.status === SessionStatus.FINISHED) {
                  this.goToResults(current);
                } else {
                  await this.loadNextQuestion();
                }
                break;
              }

              case SessionStatus.FINISHED:
                this.goToResults(session);
                break;
            }
          } catch {
            patchState(store, {view: SessionView.FAILED});
          }
        },

        /**
         * Готовит вопросы новой сессии. Счётчики берутся из ответа:
         * сервер помнит, сколько уже отвечено.
         */
        async prepare(): Promise<void> {
          patchState(store, {view: SessionView.PREPARING});

          try {
            const session = await firstValueFrom(sessionApi.prepare(requireSessionId()));
            applySession(session);
            await this.loadNextQuestion();
          } catch {
            patchState(store, {view: SessionView.FAILED});
          }
        },

        async loadNextQuestion(): Promise<void> {
          patchState(store, {
            view: SessionView.LOADING_QUESTION,
            feedback: null,
            isStreaming: false,
            isStreamInterrupted: false,
          });
          accumulated = '';

          try {
            await awaitProgressSync();

            if (store.isSessionCompleted()) {
              await this.finish();
              return;
            }

            patchState(store, {questionNumber: store.answeredCount() + 1});
            const question = await firstValueFrom(
              sessionApi.nextQuestion(requireSessionId()),
            );
            patchState(store, {question, view: SessionView.QUESTION});
          } catch {
            patchState(store, {view: SessionView.FAILED});
          }
        },

        /**
         * Дожидается, пока сервер закончит обработку ответа, и берёт прогресс из его ответа.
         * Локальный счётчик после обрыва не инкрементится: сервер мог ещё не сохранить ответ.
         */
        async syncProgress(): Promise<Session> {
          const deadline = Date.now() + PROGRESS_SYNC_TIMEOUT_MS;

          while (true) {
            const session = await firstValueFrom(sessionApi.get(requireSessionId()));
            applySession(session);

            if (session.status !== SessionStatus.PROCESSING || Date.now() >= deadline || destroyed) {
              return session;
            }

            await delay(PROGRESS_SYNC_INTERVAL_MS);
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
            requireSessionId(),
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
                patchState(store, {feedback: null});
                notificationService.error(message);
              },

              /**
               * Связь оборвалась, но обработка на сервере продолжается независимо от доставки.
               * Прогресс дожидается сервера, а не считается локально: ответ мог ещё не сохраниться.
               */
              onInterrupted: () => {
                finishStreaming();
                patchState(store, {isStreamInterrupted: true});

                progressSync = this.syncProgress();
                // Без этого обработчика отказ ожидания остался бы необработанным.
                void progressSync.catch(() => patchState(store, {view: SessionView.FAILED}));
              },
            },
          );
        },

        async submitSelfEvaluation(selfEvaluation: SelfEvaluation): Promise<void> {
          const question = store.question();

          if (question === null) {
            return;
          }

          patchState(store, {isSubmitting: true});

          try {
            const answer = await firstValueFrom(
              sessionApi.submitAnswer(requireSessionId(), {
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
            patchState(store, {isSubmitting: false});
          }
        },

        async finish(): Promise<void> {
          patchState(store, {view: SessionView.FINISHING});

          try {
            const result = await firstValueFrom(sessionApi.finish(requireSessionId()));
            navigationService.goToStats(result.topicName, contentTypeOf(result.mode), result);
          } catch {
            patchState(store, {view: SessionView.QUESTION});
          }
        },

        /**
         * Итоги завершённой сессии: списка ответов на клиенте нет,
         * страница статистики покажет статистику темы.
         */
        goToResults(session: Session): void {
          navigationService.goToStats(session.topicName, contentTypeOf(session.mode));
        },

        leave(): void {
          closeStream();
          navigationService.goHome();
        },

        destroy(): void {
          destroyed = true;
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
