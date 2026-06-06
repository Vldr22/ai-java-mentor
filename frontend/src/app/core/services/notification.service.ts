import { Injectable, signal } from '@angular/core';
import { timer } from 'rxjs';
import { take } from 'rxjs/operators';
import { NotificationType, Notification } from '@core/models/models';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly _notifications = signal<Notification[]>([]);
  private idCounter: number = 0;

  readonly notifications = this._notifications.asReadonly();

  success(message: string): void { this.show('success', message); }
  error(message: string): void { this.show('error', message); }
  info(message: string): void { this.show('info', message); }
  warning(message: string): void { this.show('warning', message); }

  dismiss(id: number): void {
    this._notifications.update(list => list.filter(n => n.id !== id));
  }

  private show(type: NotificationType, message: string): void {
    const id = ++this.idCounter;
    this._notifications.update(list => [...list, { id, type, message }]);
    timer(5000).pipe(take(1)).subscribe(() => this.dismiss(id));
  }
}
