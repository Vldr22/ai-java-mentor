import {
  MatSnackBarHorizontalPosition,
  MatSnackBarVerticalPosition,
} from '@angular/material/snack-bar';

/**
 * Параметры всплывающих уведомлений: сколько висят, как подписана кнопка,
 * где появляются и какими классами оформлены.
 */
export const NOTIFICATION = {
  DURATION_MS: 5000,
  DISMISS_LABEL: 'Закрыть',
  HORIZONTAL_POSITION: 'right' as MatSnackBarHorizontalPosition,
  VERTICAL_POSITION: 'top' as MatSnackBarVerticalPosition,
  SUCCESS_CLASS: 'notification--success',
  ERROR_CLASS: 'notification--error',
  INFO_CLASS: 'notification--info',
} as const;
