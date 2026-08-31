import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import {
  DEFAULT_ERROR_MESSAGE,
  FORBIDDEN_STATUS,
  HTTP_ERROR_MESSAGES,
} from '@constants/error-messages';
import { SILENT_ERRORS } from '@core/http/http-context';
import { AuthStore } from '@core/services/auth-store';
import { NavigationService } from '@core/services/navigation.service';
import { NotificationService } from '@core/services/notification.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);
  const authStore = inject(AuthStore);
  const navigationService = inject(NavigationService);
  const router = inject(Router);

  /**
   * Отказ в правах означает одно из двух: доступа не было изначально или роль изменилась
   * под ногами - ключ отозвали, срок истёк. Различить по статусу нельзя, поэтому
   * спрашиваем сервер, кто мы теперь. Оказались гостем - уводим на вход.
   */
  const recheckRole = async (): Promise<void> => {
    const currentUrl = router.url;

    await authStore.restore();

    if (!authStore.isAuthenticated()) {
      navigationService.goToLogin(currentUrl);
    }
  };

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (!req.context.get(SILENT_ERRORS)) {
        notifications.error(toMessage(error));
      }

      if (error.status === FORBIDDEN_STATUS && !isCurrentUserRequest(req)) {
        void recheckRole();
      }

      return throwError(() => error);
    }),
  );
};

function toMessage(error: HttpErrorResponse): string {
  return (
    error.error?.problemDetail?.detail ??
    error.error?.message ??
    HTTP_ERROR_MESSAGES[error.status] ??
    DEFAULT_ERROR_MESSAGE
  );
}

/**
 * Запрос роли исключается из проверки: отвечать отказом он не должен, но если однажды
 * начнёт - перепроверка вызывала бы саму себя без конца.
 */
function isCurrentUserRequest(request: HttpRequest<unknown>): boolean {
  return request.url.endsWith(ApiPath.CURRENT_USER);
}
