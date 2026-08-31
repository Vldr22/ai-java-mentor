import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AppRoute, RouteQueryParam } from '@config/routes';
import { FORBIDDEN_STATUS, HTTP_ERROR_MESSAGES } from '@constants/error-messages';
import { AuthStore } from '@core/services/auth-store';
import { NotificationService } from '@core/services/notification.service';

/**
 * Пускает в панель только админа. Настоящая защита остаётся на бэкенде - здесь лишь
 * не открывается заведомо недоступный экран. Перенаправление возвращается деревом
 * маршрута, а не выполняется вручную: иначе к отменённой навигации добавится вторая.
 */
export const adminGuard: CanActivateFn = (_route, state) => {
  const authStore = inject(AuthStore);
  const router = inject(Router);

  if (authStore.isAdmin()) {
    return true;
  }

  // гостю вход поможет, поэтому уводим на него и запоминаем, куда он шёл
  if (!authStore.isAuthenticated()) {
    return router.createUrlTree([`/${AppRoute.LOGIN}`], {
      queryParams: { [RouteQueryParam.RETURN_URL]: state.url },
    });
  }

  // вошедшему без прав повторный вход ничего не даст - объясняем и уводим на главную
  inject(NotificationService).error(HTTP_ERROR_MESSAGES[FORBIDDEN_STATUS]);

  return router.createUrlTree([`/${AppRoute.HOME}`]);
};
