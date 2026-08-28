import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { DEFAULT_ERROR_MESSAGE, HTTP_ERROR_MESSAGES } from '@constants/error-messages';
import { SILENT_ERRORS } from '@core/http/http-context';
import { NotificationService } from '@core/services/notification.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (!req.context.get(SILENT_ERRORS)) {
        notifications.error(toMessage(error));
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
