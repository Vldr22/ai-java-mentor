import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  computed,
  inject,
  resource,
  signal,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { ApiParam } from '@config/api-paths';
import { RouteParam } from '@config/routes';
import { AppIcon } from '@constants/icons';
import { MAX_SCORE } from '@constants/score';
import { ContentType, isContentType } from '@enums/content-type';
import { LearningMode, contentTypeOf } from '@enums/learning-mode';
import { TopicName, isTopicName } from '@enums/topic-name';
import { TopicStatsApi } from '@core/http/topic-stats-api';
import { NavigationService } from '@core/services/navigation.service';
import { AnsweredQuestionSummary, SessionResult, isSessionResult } from '@interfaces/session';
import { TopicStats } from '@interfaces/topic-stats';
import { STATS_LABELS } from '@pages/stats-page/stats-labels';
import { getScoreClass, isFullScore, toScorePercent } from '@shared/utils/score.utils';
import { toStatsSummary } from '@shared/utils/topic-stats.utils';

/**
 * Что нужно для запроса статистики темы.
 */
interface TopicStatsParams {
  topicName: TopicName;
  contentType: ContentType;
}

/**
 * Строка списка ответов: подпись вопроса и его оценка.
 */
interface AnswerView {
  questionId: string;
  title: string;
  scoreLabel: string;
  scoreClass: string;
  isKnown: boolean;
}

@Component({
  selector: 'ajm-stats-page',
  templateUrl: './stats-page.html',
  styleUrl: './stats-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonModule, MatIconModule, MatProgressBarModule],
})
export class StatsPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly topicStatsApi = inject(TopicStatsApi);
  private readonly navigationService = inject(NavigationService);

  protected readonly labels = STATS_LABELS;
  protected readonly icons = AppIcon;

  protected readonly topicName = signal<TopicName | null>(null);

  /**
   * Итоги последней сессии приходят через состояние перехода и живут только
   * до перезагрузки: завершённую сессию по идентификатору на бэкенде не получить.
   */
  protected readonly sessionResult = signal<SessionResult | null>(null);

  /** Тип содержимого известен только из адреса; без него статистика не запрашивается. */
  private readonly contentType = signal<ContentType | null>(null);

  /**
   * Накопленная статистика темы восстанавливается из адреса, поэтому переживает
   * перезагрузку. Для карточек не запрашивается: этот режим статистику не копит.
   */
  private readonly topicStats = resource<TopicStats | null, TopicStatsParams | undefined>({
    params: () => this.toStatsParams(),
    loader: ({ params }) =>
      params === undefined
        ? Promise.resolve(null)
        : firstValueFrom(this.topicStatsApi.findByTopic(params.topicName, params.contentType)),
    defaultValue: null,
  });

  /** Тип содержимого пройденной сессии; по нему решается, как называть работу. */
  private readonly sessionContentType = computed(() => {
    const mode = this.sessionResult()?.mode;

    return mode === undefined ? null : contentTypeOf(mode);
  });

  protected readonly isFlashcard = computed(
    () => this.sessionResult()?.mode === LearningMode.FLASHCARD,
  );

  protected readonly averageScore = computed(
    () => this.sessionResult()?.averageScore ?? this.topicStats.value()?.averageScore ?? null,
  );

  protected readonly scoreProgress = computed(() => toScorePercent(this.averageScore() ?? 0));

  /** Средний балл окрашивается по той же шкале, что и оценки в списке ответов. */
  protected readonly averageScoreClass = computed(() => {
    const score = this.averageScore();

    return score === null ? '' : getScoreClass(score);
  });

  protected readonly answeredCount = computed(() => this.sessionResult()?.totalQuestions ?? 0);

  protected readonly answeredLabel = computed(() =>
    this.sessionContentType() === ContentType.CODE_REVIEW
      ? this.labels.TASKS_DONE
      : this.labels.QUESTIONS_ANSWERED,
  );

  protected readonly topicSummary = computed(() => {
    const stats = this.topicStats.value();

    return stats === null ? null : toStatsSummary(stats);
  });

  protected readonly answers = computed<AnswerView[]>(() => {
    const result = this.sessionResult();

    if (result === null) {
      return [];
    }

    return result.answers.map((answer, index) => this.toAnswerView(answer, index));
  });

  ngOnInit(): void {
    this.readRouteParams();
    this.readSessionResult();
  }

  protected goHome(): void {
    this.navigationService.goHome();
  }

  /**
   * Адрес страницы правит пользователь, поэтому значения проверяются,
   * а не приводятся к типу на веру.
   */
  private readRouteParams(): void {
    const topicName = this.route.snapshot.paramMap.get(RouteParam.TOPIC_NAME);

    if (!isTopicName(topicName)) {
      this.navigationService.goHome();
      return;
    }

    this.topicName.set(topicName);

    const contentType = this.route.snapshot.queryParamMap.get(ApiParam.CONTENT_TYPE);

    if (isContentType(contentType)) {
      this.contentType.set(contentType);
    }
  }

  private readSessionResult(): void {
    const session = history.state?.session;

    if (isSessionResult(session)) {
      this.sessionResult.set(session);
    }
  }

  /**
   * Отсутствие параметров означает, что запрашивать статистику не нужно.
   */
  private toStatsParams(): TopicStatsParams | undefined {
    const topicName = this.topicName();
    const contentType = this.contentType();

    if (topicName === null || contentType === null || this.isFlashcard()) {
      return undefined;
    }

    return { topicName, contentType };
  }

  /**
   * В разборе кода вопрос - это фрагмент, показывать его в списке целиком незачем,
   * поэтому строка получает порядковую подпись.
   */
  private toAnswerView(answer: AnsweredQuestionSummary, index: number): AnswerView {
    const isCodeReview = this.sessionContentType() === ContentType.CODE_REVIEW;

    return {
      questionId: answer.questionId,
      title: isCodeReview ? `${this.labels.CODE_BLOCK} #${index + 1}` : answer.questionContent,
      scoreLabel: `${answer.score}/${MAX_SCORE}`,
      scoreClass: getScoreClass(answer.score),
      isKnown: isFullScore(answer.score),
    };
  }
}
