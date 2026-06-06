import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '@core/services/notification.service';
import { HTTP_ERROR_MESSAGES, DEFAULT_ERROR_MESSAGE } from '@core/constants/error-messages';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = error.error?.problemDetail?.detail
        ?? error.error?.message
        ?? HTTP_ERROR_MESSAGES[error.status]
        ?? DEFAULT_ERROR_MESSAGE;

      notifications.error(message);

      return throwError(() => error);
    })
  );
};
