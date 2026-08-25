import { ChangeDetectionStrategy, Component, OnInit, computed, inject, resource, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { ApiParam } from '@config/api-paths';
import { QUESTION_UNITS, SESSION_UNITS } from '@constants/plural-units';
import { RouteParam } from '@config/routes';
import { MAX_SCORE } from '@constants/score';
import { STATS_LABELS } from '@constants/stats-labels';
import { ContentType } from '@enums/content-type';
import { LearningMode } from '@enums/learning-mode';
import { TopicName } from '@enums/topic-name';
import { NavigationService } from '@core/services/navigation.service';
import { TopicStatsApi } from '@core/http/topic-stats-api';
import { AnsweredQuestionSummary, SessionResult } from '@interfaces/session';
import { TopicStats } from '@interfaces/topic-stats';
import { pluralize } from '@shared/utils/plural.utils';
import { getScoreClass, isFullScore, toScorePercent } from '@shared/utils/score.utils';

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
  imports: [MatButtonModule, MatIconModule, MatProgressBarModule]
})
export class StatsPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly topicStatsApi = inject(TopicStatsApi);
  private readonly navigationService = inject(NavigationService);

  private readonly topicName = signal<TopicName | null>(null);
  private readonly contentType = signal<ContentType>(ContentType.THEORY);

  /**
   * Итоги последней сессии приходят через состояние перехода и живут только
   * до перезагрузки: завершённую сессию по идентификатору на бэкенде не получить.
   */
  private readonly sessionResult = signal<SessionResult | null>(null);

  /**
   * Накопленная статистика темы восстанавливается из адреса, поэтому переживает
   * перезагрузку. Для карточек не запрашивается: этот режим статистику не копит.
   */
  private readonly topicStats = resource<TopicStats | null, TopicStatsParams | undefined>({
    params: () => this.toStatsParams(),
    loader: ({ params }) => params === undefined
      ? Promise.resolve(null)
      : firstValueFrom(this.topicStatsApi.findByTopic(params.topicName, params.contentType)),
    defaultValue: null
  });

  protected readonly labels = STATS_LABELS;

  protected readonly topic = this.topicName.asReadonly();
  protected readonly session = this.sessionResult.asReadonly();

  protected readonly isFlashcard = computed(() => this.sessionResult()?.mode === LearningMode.FLASHCARD);

  protected readonly averageScore = computed(() =>
    this.sessionResult()?.averageScore ?? this.topicStats.value()?.averageScore ?? null);

  protected readonly scoreProgress = computed(() => toScorePercent(this.averageScore() ?? 0));

  protected readonly answeredCount = computed(() => this.sessionResult()?.totalQuestions ?? 0);

  protected readonly answeredLabel = computed(() => this.sessionResult()?.mode === LearningMode.CODE_REVIEW
    ? STATS_LABELS.TASKS_DONE
    : STATS_LABELS.QUESTIONS_ANSWERED);

  protected readonly topicSummary = computed(() => {
    const stats = this.topicStats.value();
    if (stats === null) {
      return null;
    }

    const sessions = pluralize(stats.totalSessions, SESSION_UNITS.one, SESSION_UNITS.few, SESSION_UNITS.many);
    const questions = pluralize(stats.totalQuestions, QUESTION_UNITS.one, QUESTION_UNITS.few, QUESTION_UNITS.many);

    return `${sessions} · ${questions}`;
  });

  protected readonly answers = computed<AnswerView[]>(() => {
    const result = this.sessionResult();
    if (result === null) {
      return [];
    }

    return result.answers.map((answer, index) => this.toAnswerView(answer, index, result.mode));
  });

  ngOnInit(): void {
    this.readRouteParams();
    this.readSessionResult();
  }

  protected goHome(): void {
    this.navigationService.goHome();
  }

  private readRouteParams(): void {
    const topicName = this.route.snapshot.paramMap.get(RouteParam.TOPIC_NAME) as TopicName | null;
    if (topicName === null) {
      this.navigationService.goHome();
      return;
    }

    this.topicName.set(topicName);

    const contentType = this.route.snapshot.queryParamMap.get(ApiParam.CONTENT_TYPE) as ContentType | null;
    if (contentType !== null) {
      this.contentType.set(contentType);
    }
  }

  private readSessionResult(): void {
    const session = history.state?.session as SessionResult | undefined;
    if (session !== undefined) {
      this.sessionResult.set(session);
    }
  }

  /**
   * Отсутствие параметров означает, что запрашивать статистику не нужно.
   */
  private toStatsParams(): TopicStatsParams | undefined {
    const topicName = this.topicName();
    if (topicName === null || this.isFlashcard()) {
      return undefined;
    }

    return { topicName, contentType: this.contentType() };
  }

  private toAnswerView(answer: AnsweredQuestionSummary, index: number, mode: LearningMode): AnswerView {
    return {
      questionId: answer.questionId,
      title: mode === LearningMode.CODE_REVIEW
        ? `${STATS_LABELS.CODE_BLOCK} #${index + 1}`
        : answer.questionContent,
      scoreLabel: `${answer.score}/${MAX_SCORE}`,
      scoreClass: getScoreClass(answer.score),
      isKnown: isFullScore(answer.score)
    };
  }
}
