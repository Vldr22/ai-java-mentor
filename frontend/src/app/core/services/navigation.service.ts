import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { ApiParam } from '@config/api-paths';
import { AppRoute } from '@config/routes';
import { ContentType } from '@enums/content-type';
import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { SessionResult } from '@interfaces/session';

/**
 * Переходы между страницами приложения.
 */
@Injectable({ providedIn: 'root' })
export class NavigationService {
  private readonly router = inject(Router);

  goHome(): void {
    this.router.navigate([`/${AppRoute.HOME}`]).catch(() => {});
  }

  goToSession(sessionId: string, mode: LearningMode, sessionLength: SessionLength): void {
    this.router
      .navigate([`/${AppRoute.SESSION}`, sessionId], {
        state: { mode, sessionLength },
      })
      .catch(() => {});
  }

  /**
   * Тип контента передаётся в адресе, а не только в состоянии перехода:
   * после перезагрузки страница восстанавливает статистику темы сама.
   * Итоги сессии остаются в состоянии - на бэкенде их получить нечем.
   */
  goToStats(topicName: TopicName, contentType: ContentType, session: SessionResult): void {
    this.router
      .navigate([`/${AppRoute.STATS}`, topicName], {
        queryParams: { [ApiParam.CONTENT_TYPE]: contentType },
        state: { session },
      })
      .catch(() => {});
  }
}
