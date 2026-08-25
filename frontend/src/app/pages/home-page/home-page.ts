import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, resource, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatRippleModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { CONTENT_TYPE_UNITS, SESSION_UNITS, QUESTION_UNITS, TOPIC_UNITS } from '@constants/plural-units';
import { TOPIC_LABELS } from '@constants/topic-labels';
import {
  LEARNING_MODE_OPTIONS,
  SESSION_LENGTH_FALLBACK_LABELS,
  SESSION_LENGTH_OPTIONS
} from '@config/session-options';
import { TOPIC_CATEGORIES, TOPIC_OPTIONS, TopicCategory, TopicOption } from '@config/topics';
import { LearningMode, contentTypeOf } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { ConfigService } from '@core/services/config.service';
import { NavigationService } from '@core/services/navigation.service';
import { SessionApi } from '@core/http/session-api';
import { TopicStatsApi } from '@core/http/topic-stats-api';
import { TopicStats } from '@interfaces/topic-stats';
import { pluralize } from '@shared/utils/plural.utils';
import { toScorePercent } from '@shared/utils/score.utils';

/**
 * Тема с накопленной статистикой и готовыми к показу подписями.
 */
interface TopicView {
  name: TopicName;
  label: string;
  score: number | null;
  progress: number;
  summary: string;
}

/**
 * Группа тем одной категории.
 */
interface TopicGroupView {
  category: TopicCategory;
  topicsLabel: string;
  topics: TopicView[];
}

/**
 * Длина сессии с подписью, зависящей от типа контента.
 */
interface SessionLengthView {
  length: SessionLength;
  label: string;
}

@Component({
  selector: 'ajm-home-page',
  templateUrl: './home-page.html',
  styleUrl: './home-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonToggleModule, MatIconModule, MatProgressBarModule, MatRippleModule]
})
export class HomePage {
  private readonly sessionApi = inject(SessionApi);
  private readonly topicStatsApi = inject(TopicStatsApi);
  private readonly configService = inject(ConfigService);
  private readonly navigationService = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly learningModeOptions = LEARNING_MODE_OPTIONS;
  protected readonly labels = TOPIC_LABELS;

  protected readonly selectedMode = signal(LearningMode.QUIZ);

  /**
   * Короткая сессия по умолчанию: она доступна при любой роли,
   * поэтому первый запуск проходит без отказа по лимитам.
   */
  protected readonly selectedLength = signal(SessionLength.SHORT);
  protected readonly isCreatingSession = signal(false);

  private readonly contentType = computed(() => contentTypeOf(this.selectedMode()));

  /**
   * Статистика перезапрашивается сама при смене типа контента:
   * теория и код-ревью считаются раздельно.
   */
  private readonly topicStats = resource({
    params: () => ({ contentType: this.contentType() }),
    loader: ({ params }) => firstValueFrom(this.topicStatsApi.findAll(params.contentType)),
    defaultValue: [] as TopicStats[]
  });

  protected readonly isStatsLoading = this.topicStats.isLoading;

  private readonly statsByTopic = computed(() =>
    new Map(this.topicStats.value().map(stats => [stats.topicName, stats])));

  protected readonly topicGroups = computed<TopicGroupView[]>(() => {
    const contentType = this.contentType();
    const statsByTopic = this.statsByTopic();

    return Object.values(TOPIC_CATEGORIES)
      .map(category => {
        const topics = TOPIC_OPTIONS
          .filter(option => option.category === category && option.contentTypes.includes(contentType))
          .map(option => this.toTopicView(option, statsByTopic.get(option.name) ?? null));

        return {
          category,
          topics,
          topicsLabel: pluralize(topics.length, TOPIC_UNITS.one, TOPIC_UNITS.few, TOPIC_UNITS.many)
        };
      })
      .filter(group => group.topics.length > 0);
  });

  protected readonly sessionLengths = computed<SessionLengthView[]>(() => {
    const contentType = this.contentType();
    const units = CONTENT_TYPE_UNITS[contentType];

    return SESSION_LENGTH_OPTIONS.map(length => {
      const maxQuestions = this.configService.maxQuestions(length, contentType);

      return {
        length,
        label: maxQuestions === null
          ? SESSION_LENGTH_FALLBACK_LABELS[length]
          : pluralize(maxQuestions, units.one, units.few, units.many)
      };
    });
  });

  protected selectMode(mode: LearningMode): void {
    this.selectedMode.set(mode);
  }

  protected selectLength(length: SessionLength): void {
    this.selectedLength.set(length);
  }

  protected startSession(topicName: TopicName): void {
    this.isCreatingSession.set(true);

    this.sessionApi.create(topicName, this.selectedMode(), this.selectedLength())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: session => this.navigationService.goToSession(session.sessionId, session.mode, session.sessionLength),
        error: () => this.isCreatingSession.set(false)
      });
  }

  private toTopicView(option: TopicOption, stats: TopicStats | null): TopicView {
    const score = stats?.averageScore ?? null;

    return {
      name: option.name,
      label: option.label,
      score,
      progress: score === null ? 0 : toScorePercent(score),
      summary: stats === null ? TOPIC_LABELS.NEW : this.toStatsSummary(stats)
    };
  }

  private toStatsSummary(stats: TopicStats): string {
    const sessions = pluralize(stats.totalSessions, SESSION_UNITS.one, SESSION_UNITS.few, SESSION_UNITS.many);
    const questions = pluralize(stats.totalQuestions, QUESTION_UNITS.one, QUESTION_UNITS.few, QUESTION_UNITS.many);

    return `${sessions} · ${questions}`;
  }
}
