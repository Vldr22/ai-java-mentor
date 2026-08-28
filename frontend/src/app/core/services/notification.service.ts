import { inject, Injectable } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NOTIFICATION } from '@constants/notification';

/**
 * Короткие уведомления пользователю.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.show(message, NOTIFICATION.SUCCESS_CLASS);
  }

  error(message: string): void {
    this.show(message, NOTIFICATION.ERROR_CLASS);
  }

  info(message: string): void {
    this.show(message, NOTIFICATION.INFO_CLASS);
  }

  private show(message: string, panelClass: string): void {
    this.snackBar.open(message, NOTIFICATION.DISMISS_LABEL, {
      duration: NOTIFICATION.DURATION_MS,
      panelClass,
      horizontalPosition: NOTIFICATION.HORIZONTAL_POSITION,
      verticalPosition: NOTIFICATION.VERTICAL_POSITION,
    });
  }
}
