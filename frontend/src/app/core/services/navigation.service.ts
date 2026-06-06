import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import {TopicName, LearningMode, SessionLength} from '@core/models/models';

@Injectable({ providedIn: 'root' })
export class NavigationService {
  private readonly router = inject(Router);

  goHome(): void {
    this.router.navigate(['/'])
      .catch(() => {});
  }

  goToSession(sessionId: string, mode: LearningMode, sessionLength?: SessionLength): void {
    this.router.navigate(['/session', sessionId], {
      state: { mode, sessionLength }
    }).catch(() => {});
  }

  goToStats(topicName: TopicName): void {
    this.router.navigate(['/stats', topicName])
      .catch(() => {});
  }
}
