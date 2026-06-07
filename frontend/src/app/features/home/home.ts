import {ChangeDetectionStrategy, Component, DestroyRef, inject, OnInit, signal, computed} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {ApiService} from '@core/services/api.service';
import {NavigationService} from '@core/services/navigation.service';
import {TopicName, LearningMode, TopicStats, SessionLength} from '@core/models/models';
import {buildTopicGroups} from '@shared/utils/topic.utils';
import {getScoreColor} from '@shared/utils/score.utils';
import {pluralize} from '@shared/utils/plural.utils';

const LEARNING_MODE = {
  QUIZ: 'QUIZ' as LearningMode,
  FLASHCARD: 'FLASHCARD' as LearningMode
};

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

  protected readonly isLoading = signal(false);
  protected readonly isStatsLoading = signal(true);
  protected readonly selectedMode = signal<LearningMode>('QUIZ');
  protected readonly selectedLength = signal<SessionLength>('MEDIUM');

  private readonly statsMap = signal<Map<string, TopicStats>>(new Map());

  protected readonly topicGroups = computed(() => {
    const map = this.statsMap();
    return buildTopicGroups().map(group => ({
      ...group,
      topics: group.topics.map(topic => ({
        ...topic,
        stats: map.get(topic.name) ?? null
      }))
    }));
  });

  protected readonly LearningMode = LEARNING_MODE;
  protected readonly getScoreColor = getScoreColor;
  protected readonly pluralize = pluralize;

  ngOnInit(): void {
    this.loadAllStats();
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

  private loadAllStats(): void {
    this.api.getAllTopicStats()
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
