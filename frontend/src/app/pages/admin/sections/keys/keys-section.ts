import { ChangeDetectionStrategy, Component, computed, inject, resource, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { firstValueFrom } from 'rxjs';
import { AppIcon } from '@constants/icons';
import { AccessKeyStatus } from '@enums/access-key-status';
import { AdminAccessKeyApi } from '@core/http/admin-access-key-api';
import { NotificationService } from '@core/services/notification.service';
import { AccessKey, CreatedAccessKey } from '@interfaces/access-key';
import {
  DESCRIPTION_MAX_LENGTH,
  KEYS_COLUMNS,
  KEYS_LABELS,
  KEY_STATUS_LABELS,
} from '@pages/admin/sections/keys/keys-labels';
import { ConfirmDialog, ConfirmDialogData } from '@shared/ui/confirm-dialog/confirm-dialog';
import { formatIsoDateTime } from '@shared/utils/format.utils';

@Component({
  selector: 'ajm-keys-section',
  templateUrl: './keys-section.html',
  styleUrl: './keys-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatTableModule,
  ],
})
export class KeysSection {
  private readonly adminAccessKeyApi = inject(AdminAccessKeyApi);
  private readonly notificationService = inject(NotificationService);
  private readonly dialog = inject(MatDialog);

  protected readonly labels = KEYS_LABELS;
  protected readonly columns = KEYS_COLUMNS;
  protected readonly icons = AppIcon;
  protected readonly activeStatus = AccessKeyStatus.ACTIVE;

  protected readonly maxLength = DESCRIPTION_MAX_LENGTH;

  protected readonly description = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(DESCRIPTION_MAX_LENGTH)],
  });

  private readonly descriptionValue = toSignal(this.description.valueChanges, {
    initialValue: '',
  });

  protected readonly isCreating = signal(false);

  /** Созданный ключ держим на экране, пока админ его не закроет: второй раз не покажем. */
  protected readonly createdKey = signal<CreatedAccessKey | null>(null);

  private readonly keysResource = resource({
    loader: () => firstValueFrom(this.adminAccessKeyApi.findAll()),
    defaultValue: [] as AccessKey[],
  });

  protected readonly keys = this.keysResource.value;
  protected readonly isLoading = this.keysResource.isLoading;

  protected readonly canCreate = computed(
    () => this.descriptionValue().trim().length > 0 && !this.isCreating(),
  );

  protected readonly createLabel = computed(() =>
    this.isCreating() ? this.labels.CREATING : this.labels.CREATE,
  );

  protected readonly formatIsoDateTime = formatIsoDateTime;

  /**
   * Строка таблицы приходит в шаблон нетипизированной, поэтому подпись статуса
   * берётся методом: так проверка типов остаётся на стороне кода.
   */
  protected statusLabel(status: AccessKeyStatus): string {
    return KEY_STATUS_LABELS[status];
  }

  protected async create(): Promise<void> {
    if (!this.canCreate()) {
      return;
    }

    this.isCreating.set(true);

    try {
      const created = await firstValueFrom(
        this.adminAccessKeyApi.create(this.description.value.trim()),
      );

      this.createdKey.set(created);
      this.description.reset();
      this.keysResource.reload();
    } catch {
      // об отказе сообщил перехватчик
    } finally {
      this.isCreating.set(false);
    }
  }

  protected async copyKey(): Promise<void> {
    const created = this.createdKey();

    if (created === null) {
      return;
    }

    try {
      await navigator.clipboard.writeText(created.key);
      this.notificationService.success(this.labels.COPIED);
    } catch {
      this.notificationService.error(this.labels.COPY_FAILED);
    }
  }

  protected dismissCreated(): void {
    this.createdKey.set(null);
  }

  /**
   * Отключение спрашивают подтверждением: владелец теряет доступ немедленно.
   * Возврат в строй ничего не рушит, поэтому выполняется сразу.
   */
  protected toggleStatus(key: AccessKey): void {
    if (key.status !== AccessKeyStatus.ACTIVE) {
      void this.updateStatus(key.id, AccessKeyStatus.ACTIVE);
      return;
    }

    const data: ConfirmDialogData = {
      title: this.labels.DEACTIVATE_TITLE,
      message: this.labels.DEACTIVATE_MESSAGE,
      confirmLabel: this.labels.DEACTIVATE_CONFIRM,
      cancelLabel: this.labels.DEACTIVATE_CANCEL,
    };

    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed === true) {
          void this.updateStatus(key.id, AccessKeyStatus.INACTIVE);
        }
      });
  }

  private async updateStatus(id: string, status: AccessKeyStatus): Promise<void> {
    try {
      await firstValueFrom(this.adminAccessKeyApi.updateStatus(id, status));
      this.keysResource.reload();
    } catch {
      // об отказе сообщил перехватчик
    }
  }
}
