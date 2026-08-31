import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { RouteQueryParam } from '@config/routes';
import { DEFAULT_ERROR_MESSAGE, HTTP_ERROR_MESSAGES } from '@constants/error-messages';
import { AppIcon } from '@constants/icons';
import { AuthStore } from '@core/services/auth-store';
import { NavigationService } from '@core/services/navigation.service';
import {
  ACCESS_REQUEST_EMAIL,
  LOGIN_ERROR_MESSAGES,
  LOGIN_LABELS,
  REJECTED_ERROR,
} from '@pages/login-page/login-labels';

@Component({
  selector: 'ajm-login-page',
  templateUrl: './login-page.html',
  styleUrl: './login-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
  ],
})
export class LoginPage {
  private readonly route = inject(ActivatedRoute);
  private readonly authStore = inject(AuthStore);
  private readonly navigationService = inject(NavigationService);

  protected readonly labels = LOGIN_LABELS;
  protected readonly icons = AppIcon;
  protected readonly mailtoLink = `mailto:${ACCESS_REQUEST_EMAIL}`;

  protected readonly key = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required],
  });

  /**
   * Текст отказа сервера. Поле помечается ошибкой, а само сообщение хранится здесь:
   * причин отказа несколько, и подставлять их в mat-error надо готовой строкой.
   */
  protected readonly rejectionMessage = signal<string | null>(null);

  protected readonly isKeyVisible = signal(false);
  protected readonly isSubmitting = signal(false);

  private readonly keyValue = toSignal(this.key.valueChanges, { initialValue: this.key.value });

  protected readonly canSubmit = computed(
    () => this.keyValue().trim().length > 0 && !this.isSubmitting(),
  );

  protected readonly submitLabel = computed(() =>
    this.isSubmitting() ? this.labels.SUBMITTING : this.labels.SUBMIT,
  );

  constructor() {
    if (this.authStore.isAuthenticated()) {
      this.navigationService.goHome();
    }
  }

  protected toggleKeyVisibility(): void {
    this.isKeyVisible.update((visible) => !visible);
  }

  protected async submit(): Promise<void> {
    if (!this.canSubmit()) {
      return;
    }

    this.isSubmitting.set(true);
    this.rejectionMessage.set(null);

    try {
      await this.authStore.login(this.key.value.trim());
      this.navigationService.goAfterLogin(this.returnUrl());
    } catch (error) {
      this.reject(this.toErrorMessage(error));
    } finally {
      this.isSubmitting.set(false);
    }
  }

  protected goHome(): void {
    this.navigationService.goHome();
  }

  /**
   * Помечает поле ошибкой, чтобы mat-error показался. Отметка «трогали» нужна на случай
   * отправки по Enter: без неё поле считается нетронутым и ошибку не покажет.
   * Правка ключа снимет ошибку сама - проверки перезапускаются при вводе.
   */
  private reject(message: string): void {
    this.rejectionMessage.set(message);
    this.key.setErrors({ [REJECTED_ERROR]: true });
    this.key.markAsTouched();
  }

  private returnUrl(): string | null {
    return this.route.snapshot.queryParamMap.get(RouteQueryParam.RETURN_URL);
  }

  /**
   * У неверного ключа и перебора попыток на этой странице свой текст,
   * остальное берётся из общей карты сообщений.
   */
  private toErrorMessage(error: unknown): string {
    if (!(error instanceof HttpErrorResponse)) {
      return DEFAULT_ERROR_MESSAGE;
    }

    return (
      LOGIN_ERROR_MESSAGES[error.status] ??
      HTTP_ERROR_MESSAGES[error.status] ??
      DEFAULT_ERROR_MESSAGE
    );
  }
}
