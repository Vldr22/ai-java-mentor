import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  computed,
  inject,
  resource,
  signal,
} from '@angular/core';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonToggleChange, MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatRippleModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { finalize, firstValueFrom } from 'rxjs';
import {
  LEARNING_MODE_OPTIONS,
  SESSION_LENGTH_FALLBACK_LABELS,
  SESSION_LENGTH_OPTIONS,
} from '@config/session-options';
import { TOPIC_CATEGORIES, TOPIC_OPTIONS, TopicCategory, TopicOption } from '@config/topics';
import { CONTENT_TYPE_UNITS, SESSION_UNITS, TOPIC_UNITS } from '@constants/plural-units';
import { ContentType } from '@enums/content-type';
import { LearningMode, contentTypeOf, isLearningMode } from '@enums/learning-mode';
import { SessionLength, isSessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { SessionApi } from '@core/http/session-api';
import { TopicStatsApi } from '@core/http/topic-stats-api';
import { AuthStore } from '@core/services/auth-store';
import { ConfigService } from '@core/services/config.service';
import { NavigationService } from '@core/services/navigation.service';
import { TopicStats } from '@interfaces/topic-stats';
import { HOME_LABELS } from '@pages/home-page/home-labels';
import { pluralize } from '@shared/utils/plural.utils';
import { getScoreClass, toScorePercent } from '@shared/utils/score.utils';
import { toStatsSummary } from '@shared/utils/topic-stats.utils';

/**
 * Тема с накопленной статистикой и готовыми к показу подписями.
 */
interface TopicView {
  name: TopicName;
  label: string;
  score: number | null;
  scoreClass: string;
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
  isDisabled: boolean;
}

@Component({
  selector: 'ajm-home-page',
  templateUrl: './home-page.html',
  styleUrl: './home-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonToggleModule, MatIconModule, MatProgressBarModule, MatRippleModule],
})
export class HomePage {
  private readonly sessionApi = inject(SessionApi);
  private readonly topicStatsApi = inject(TopicStatsApi);
  private readonly configService = inject(ConfigService);
  private readonly authStore = inject(AuthStore);
  private readonly navigationService = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly labels = HOME_LABELS;
  protected readonly learningModeOptions = LEARNING_MODE_OPTIONS;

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
    loader: ({ params }) => this.loadStats(params.contentType),
    defaultValue: [] as TopicStats[],
  });

  private readonly statsByTopic = computed(
    () => new Map(this.topicStats.value().map((stats) => [stats.topicName, stats])),
  );

  protected readonly isStatsLoading = this.topicStats.isLoading;

  protected readonly topicGroups = computed<TopicGroupView[]>(() =>
    Object.values(TOPIC_CATEGORIES)
      .map((category) => this.toTopicGroupView(category))
      .filter((group) => group.topics.length > 0),
  );

  protected readonly sessionLengths = computed<SessionLengthView[]>(() =>
    SESSION_LENGTH_OPTIONS.map((length) => this.toSessionLengthView(length)),
  );

  /**
   * Пояснение к демо-режиму. Показывается только гостю и только когда настройки
   * загрузились: выдумывать числа нельзя, а без них строка бессмысленна.
   * Про длину сессии не пишем - о ней говорят неактивные переключатели.
   */
  protected readonly demoHint = computed<string | null>(() => {
    const limits = this.configService.demoLimits();

    if (this.authStore.isAuthenticated() || limits === null) {
      return null;
    }

    const parts = [
      `${pluralize(
        limits.maxSessionsPerMode,
        SESSION_UNITS.one,
        SESSION_UNITS.few,
        SESSION_UNITS.many,
      )} ${this.labels.DEMO_SESSIONS_SUFFIX}`,
    ];

    const maxQuestions = limits.maxQuestions[this.selectedMode()];

    if (maxQuestions !== undefined) {
      parts.push(`${this.labels.DEMO_QUESTIONS_PREFIX} ${this.toQuestionsLabel(maxQuestions, this.contentType())}`);
    }

    return `${this.labels.DEMO_PREFIX} ${parts.join(', ')}. ${this.labels.DEMO_KEY_HINT}`;
  });

  /**
   * Переключатель Material отдаёт значение нетипизированным,
   * поэтому режим и длина проверяются, а не принимаются на веру.
   */
  protected selectMode(event: MatButtonToggleChange): void {
    if (isLearningMode(event.value)) {
      this.selectedMode.set(event.value);
    }
  }

  protected selectLength(event: MatButtonToggleChange): void {
    if (isSessionLength(event.value)) {
      this.selectedLength.set(event.value);
    }
  }

  /**
   * Создаёт сессию и переходит к ней. Признак работы снимается в любом исходе:
   * при отказе - чтобы дать повторить, при успехе - на случай несостоявшегося перехода.
   */
  protected startSession(topicName: TopicName): void {
    this.isCreatingSession.set(true);

    this.sessionApi
      .create(topicName, this.selectedMode(), this.selectedLength())
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isCreatingSession.set(false)),
      )
      .subscribe({
        next: (session) =>
          this.navigationService.goToSession(
            session.sessionId,
            session.mode,
            session.sessionLength,
          ),
      });
  }

  /**
   * Отказ запроса не считается сбоем страницы: темы известны из справочника,
   * неизвестна только статистика. Поэтому вместо ошибки - пустая статистика,
   * и карточки показываются как непройденные. О самой ошибке сообщает перехватчик.
   */
  private async loadStats(contentType: ContentType): Promise<TopicStats[]> {
    try {
      return await firstValueFrom(this.topicStatsApi.findAll(contentType));
    } catch {
      return [];
    }
  }

  private toTopicGroupView(category: TopicCategory): TopicGroupView {
    const topics = this.toCategoryTopics(category);

    return {
      category,
      topics,
      topicsLabel: pluralize(topics.length, TOPIC_UNITS.one, TOPIC_UNITS.few, TOPIC_UNITS.many),
    };
  }

  private toCategoryTopics(category: TopicCategory): TopicView[] {
    const contentType = this.contentType();
    const statsByTopic = this.statsByTopic();

    return TOPIC_OPTIONS.filter(
      (option) => option.category === category && option.contentTypes.includes(contentType),
    ).map((option) => this.toTopicView(option, statsByTopic.get(option.name) ?? null));
  }

  private toTopicView(option: TopicOption, stats: TopicStats | null): TopicView {
    const score = stats?.averageScore ?? null;

    return {
      name: option.name,
      label: option.label,
      score,
      scoreClass: score === null ? '' : getScoreClass(score),
      progress: score === null ? 0 : toScorePercent(score),
      summary: stats === null ? this.labels.NEW_TOPIC : toStatsSummary(stats),
    };
  }

  private toSessionLengthView(length: SessionLength): SessionLengthView {
    const contentType = this.contentType();
    const maxQuestions = this.configService.maxQuestions(length, contentType);

    return {
      length,
      label:
        maxQuestions === null
          ? SESSION_LENGTH_FALLBACK_LABELS[length]
          : this.toQuestionsLabel(maxQuestions, contentType),
      isDisabled: this.isLengthLocked(length),
    };
  }

  /**
   * Пока настройки не загрузились, ничего не запираем: гость упрётся в отказ сервера,
   * но выдуманное ограничение было бы хуже.
   */
  private isLengthLocked(length: SessionLength): boolean {
    const limits = this.configService.demoLimits();

    if (this.authStore.isAuthenticated() || limits === null) {
      return false;
    }

    return length !== limits.sessionLength;
  }

  private toQuestionsLabel(count: number, contentType: ContentType): string {
    const units = CONTENT_TYPE_UNITS[contentType];

    return pluralize(count, units.one, units.few, units.many);
  }
}
