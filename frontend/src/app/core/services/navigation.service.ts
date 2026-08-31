import { inject, Injectable } from '@angular/core';
import { NavigationExtras, Router } from '@angular/router';
import { ApiParam } from '@config/api-paths';
import { AdminRoute, AppRoute, RouteQueryParam } from '@config/routes';
import { NAVIGATION_FAILED_MESSAGE } from '@constants/error-messages';
import { ContentType } from '@enums/content-type';
import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { NotificationService } from '@core/services/notification.service';
import { SessionResult } from '@interfaces/session';

/**
 * Переходы между страницами приложения.
 */
@Injectable({ providedIn: 'root' })
export class NavigationService {
  private readonly router = inject(Router);
  private readonly notificationService = inject(NotificationService);

  goHome(): void {
    this.navigateTo([`/${AppRoute.HOME}`]);
  }

  goToAdmin(): void {
    this.navigateTo([`/${AppRoute.ADMIN}`]);
  }

  goToAdminQuestions(): void {
    this.navigateTo([`/${AppRoute.ADMIN}`, AdminRoute.QUESTIONS]);
  }

  /**
   * Пул конкретной пары. Тема в пути, тип контента в строке запроса -
   * та же форма, что у страницы статистики.
   */
  goToTopicQuestions(topicName: TopicName, contentType: ContentType): void {
    this.navigateTo([`/${AppRoute.ADMIN}`, AdminRoute.QUESTIONS, topicName], {
      queryParams: { [ApiParam.CONTENT_TYPE]: contentType },
    });
  }

  goToLogin(returnUrl: string): void {
    this.navigateTo([`/${AppRoute.LOGIN}`], {
      queryParams: { [RouteQueryParam.RETURN_URL]: returnUrl },
    });
  }

  /**
   * Возвращает туда, откуда увела проверка доступа. Адрес приходит из строки запроса,
   * поэтому уводится только внутрь приложения: чужой адрес роутер не разберёт
   * и отправит по правилу для неизвестных путей.
   */
  goAfterLogin(returnUrl: string | null): void {
    if (returnUrl === null) {
      this.goHome();
      return;
    }

    this.router
      .navigateByUrl(returnUrl)
      .catch(() => this.notificationService.error(NAVIGATION_FAILED_MESSAGE));
  }

  goToSession(sessionId: string, mode: LearningMode, sessionLength: SessionLength): void {
    this.navigateTo([`/${AppRoute.SESSION}`, sessionId], {
      state: { mode, sessionLength },
    });
  }

  /**
   * Тип контента передаётся в адресе, а не только в состоянии перехода:
   * после перезагрузки страница восстанавливает статистику темы сама.
   * Итоги сессии остаются в состоянии - на бэкенде их получить нечем.
   */
  goToStats(topicName: TopicName, contentType: ContentType, session: SessionResult): void {
    this.navigateTo([`/${AppRoute.STATS}`, topicName], {
      queryParams: { [ApiParam.CONTENT_TYPE]: contentType },
      state: { session },
    });
  }

  /**
   * Переход может не состояться - например, страницу отклонит будущая проверка доступа.
   * Скрывать это нельзя: пользователь остался бы на месте без объяснения.
   */
  private navigateTo(commands: string[], extras?: NavigationExtras): void {
    this.router
      .navigate(commands, extras)
      .catch(() => this.notificationService.error(NAVIGATION_FAILED_MESSAGE));
  }
}
