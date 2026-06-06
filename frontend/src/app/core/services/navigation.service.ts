import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { TopicName, LearningMode } from '@core/models/models';

@Injectable({ providedIn: 'root' })
export class NavigationService {
  private readonly router = inject(Router);

  goHome(): void {
    this.router.navigate(['/'])
      .catch(() => {});
  }

  goToSession(sessionId: string, mode: LearningMode): void {
    this.router.navigate(['/session', sessionId], {
      state: { mode }
    }).catch(() => {});
  }

  goToStats(topicName: TopicName): void {
    this.router.navigate(['/stats', topicName])
      .catch(() => {});
  }
}
