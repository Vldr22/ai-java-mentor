import { ChangeDetectionStrategy, Component, computed, inject, resource, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { ApiParam } from '@config/api-paths';
import { RouteParam } from '@config/routes';
import { QUESTION_UNITS, SESSION_UNITS } from '@config/plural-units';
import { ContentType } from '@enums/content-type';
import { LearningMode } from '@enums/learning-mode';
import { TopicName } from '@enums/topic-name';
import { NavigationService } from '@core/services/navigation.service';
import { TopicStatsApi } from '@core/http/topic-stats-api';
import { SessionResult } from '@interfaces/session';
import { TopicStats } from '@interfaces/topic-stats';
import { pluralize } from '@shared/utils/plural.utils';
import { getScoreClass } from '@shared/utils/score.utils';

/** Максимальный балл за ответ. */
const MAX_SCORE = 10;

/**
 * Строка списка ответов: подпись вопроса и его оценка.
 */
interface AnswerView {
  questionId: string;
  title: string;
  score: number;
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
export class StatsPage {
  private readonly route = inject(ActivatedRoute);
  private readonly topicStatsApi = inject(TopicStatsApi);
  private readonly navigationService = inject(NavigationService);

  protected readonly topicName = signal<TopicName | null>(null);
  private readonly contentType = signal<ContentType>(ContentType.THEORY);

  /**
   * Итоги последней сессии приходят через состояние перехода и живут только
   * до перезагрузки: на бэкенде завершённую сессию по идентификатору не получить.
   */
  protected readonly sessionResult = signal<SessionResult | null>(null);

  /**
   * Накопленная статистика темы восстанавливается из адреса,
   * поэтому переживает перезагрузку страницы.
   */
  private readonly topicStats = resource({
    params: () => ({ topicName: this.topicName(), contentType: this.contentType() }),
    loader: ({ params }) => params.topicName === null
      ? Promise.resolve(null)
      : firstValueFrom(this.topicStatsApi.findByTopic(params.topicName, params.contentType)),
    defaultValue: null as TopicStats | null
  });

  protected readonly isFlashcard = computed(() => this.sessionResult()?.mode === LearningMode.FLASHCARD);

  protected readonly averageScore = computed(() =>
    this.sessionResult()?.averageScore ?? this.topicStats.value()?.averageScore ?? null);

  protected readonly scoreProgress = computed(() => (this.averageScore() ?? 0) * MAX_SCORE);

  protected readonly answeredLabel = computed(() =>
    this.sessionResult()?.mode === LearningMode.CODE_REVIEW ? 'Заданий выполнено' : 'Вопросов отвечено');

  protected readonly answeredCount = computed(() => this.sessionResult()?.totalQuestions ?? 0);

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

    const isCodeReview = result.mode === LearningMode.CODE_REVIEW;

    return result.answers.map((answer, index) => ({
      questionId: answer.questionId,
      title: isCodeReview ? `Блок кода #${index + 1}` : answer.questionContent,
      score: answer.score,
      scoreLabel: `${answer.score}/${MAX_SCORE}`,
      scoreClass: getScoreClass(answer.score),
      isKnown: answer.score === MAX_SCORE
    }));
  });

  constructor() {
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
}
