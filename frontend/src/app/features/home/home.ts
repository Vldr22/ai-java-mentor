import {ChangeDetectionStrategy, Component, DestroyRef, effect, inject, Injector, OnInit, signal, computed} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {ApiService} from '@core/services/api.service';
import {NavigationService} from '@core/services/navigation.service';
import {TopicName, LearningMode, TopicStats, SessionLength, ContentType} from '@core/models/models';
import {buildTopicGroups} from '@shared/utils/topic.utils';
import {pluralize} from '@shared/utils/plural.utils';
import {LEARNING_MODE} from '@shared/constants/ui-enums';

@Component({
  selector: 'ajm-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HomeComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly nav = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly injector = inject(Injector);

  protected readonly isLoading = signal(false);
  protected readonly isStatsLoading = signal(true);
  protected readonly selectedMode = signal<LearningMode>('QUIZ');
  protected readonly selectedLength = signal<SessionLength>('MEDIUM');

  private readonly statsMap = signal<Map<string, TopicStats>>(new Map());

  private readonly contentTypeForMode = computed<ContentType>(() =>
    this.selectedMode() === 'CODE_REVIEW' ? 'CODE_REVIEW' : 'THEORY'
  );

  protected readonly topicGroups = computed(() => {
    const map = this.statsMap();
    return buildTopicGroups(this.selectedMode()).map(group => ({
      ...group,
      topics: group.topics.map(topic => ({
        ...topic,
        stats: map.get(topic.name) ?? null
      }))
    }));
  });

  protected readonly sessionLengthLabels = computed((): Record<SessionLength, string> => {
    if (this.selectedMode() === 'CODE_REVIEW') {
      return { SHORT: '3 задачи', MEDIUM: '5 задач', LONG: '8 задач' };
    }
    return { SHORT: '5 вопросов', MEDIUM: '10 вопросов', LONG: '20 вопросов' };
  });

  protected readonly LearningMode = LEARNING_MODE;
  protected readonly pluralize = pluralize;

  ngOnInit(): void {
    effect(() => this.loadAllStats(this.contentTypeForMode()), { injector: this.injector });
  }

  protected selectMode(mode: LearningMode): void {
    this.selectedMode.set(mode);
  }

  protected selectLength(length: SessionLength): void {
    this.selectedLength.set(length);
  }

  protected startSession(topicName: TopicName): void {
    this.isLoading.set(true);
    this.api.createSession(topicName, this.selectedMode(), this.selectedLength())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: session => this.nav.goToSession(session.sessionId, session.mode, session.sessionLength),
        error: () => this.isLoading.set(false)
      });
  }

  private loadAllStats(contentType: ContentType): void {
    this.isStatsLoading.set(true);
    this.api.getAllTopicStats(contentType)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: stats => {
          this.statsMap.set(new Map(stats.map(s => [s.topicName, s])));
          this.isStatsLoading.set(false);
        },
        error: () => this.isStatsLoading.set(false)
      });
  }
}
