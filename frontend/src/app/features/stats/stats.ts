import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NavigationService } from '@core/services/navigation.service';
import { Session } from '@core/models/models';
import { getScoreWidth } from '@shared/utils/score.utils';

@Component({
  selector: 'ajm-stats',
  templateUrl: './stats.html',
  styleUrl: './stats.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: []
})
export class StatsComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly nav = inject(NavigationService);

  protected readonly topicName = signal<string>('');
  protected readonly session = signal<Session | null>(null);

  protected readonly getScoreWidth = getScoreWidth;

  ngOnInit(): void {
    const topic = this.route.snapshot.paramMap.get('topicName');
    const session = history.state?.session as Session | undefined;

    if (!topic) {
      this.nav.goHome();
      return;
    }

    this.topicName.set(topic);
    if (session) {
      this.session.set(session);
    }
  }

  protected goHome(): void {
    this.nav.goHome();
  }

  protected startNewSession(): void {
    this.nav.goHome();
  }
}
