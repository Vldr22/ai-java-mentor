import { ChangeDetectionStrategy, Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ApiService } from '@core/services/api.service';
import { NavigationService } from '@core/services/navigation.service';
import { TopicStats, TopicName } from '@core/models/models';
import { getScoreColor, getScoreWidth } from '@shared/utils/score.utils';

@Component({
  selector: 'ajm-stats',
  templateUrl: './stats.html',
  styleUrl: './stats.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DatePipe]
})
export class StatsComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);
  private readonly nav = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly stats = signal<TopicStats | null>(null);
  protected readonly isLoading = signal(true);
  protected readonly topicName = signal<string>('');

  protected readonly getScoreColor = getScoreColor;
  protected readonly getScoreWidth = getScoreWidth;

  ngOnInit(): void {
    const topic = this.route.snapshot.paramMap.get('topicName');
    if (!topic) {
      this.nav.goHome();
      return;
    }
    this.topicName.set(topic);
    this.loadStats(topic as TopicName);
  }

  private loadStats(topicName: TopicName): void {
    this.api.getTopicStats(topicName)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: stats => {
          this.stats.set(stats);
          this.isLoading.set(false);
        },
        error: () => this.isLoading.set(false)
      });
  }

  protected goHome(): void {
    this.nav.goHome();
  }

  protected startNewSession(): void {
    this.nav.goHome();
  }
}
