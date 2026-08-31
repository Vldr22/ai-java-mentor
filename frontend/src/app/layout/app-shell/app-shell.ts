import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AppIcon } from '@constants/icons';
import { AuthStore } from '@core/services/auth-store';
import { NavigationService } from '@core/services/navigation.service';
import { ROLE_LABELS, SHELL_LABELS } from '@layout/app-shell/shell-labels';

/**
 * Рама приложения: узкая полоса управления учётной записью и место под страницу.
 * Полноценной шапки нет намеренно - переходить между страницами через меню незачем,
 * а название приложения уже написано на главной.
 */
@Component({
  selector: 'ajm-app-shell',
  templateUrl: './app-shell.html',
  styleUrl: './app-shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterOutlet, MatButtonModule, MatIconModule],
})
export class AppShell {
  private readonly authStore = inject(AuthStore);
  private readonly navigationService = inject(NavigationService);
  private readonly router = inject(Router);

  protected readonly labels = SHELL_LABELS;
  protected readonly icons = AppIcon;

  protected readonly isAuthenticated = this.authStore.isAuthenticated;
  protected readonly isAdmin = this.authStore.isAdmin;
  protected readonly roleLabel = computed(() => ROLE_LABELS[this.authStore.role()]);

  protected goToAdmin(): void {
    this.navigationService.goToAdmin();
  }

  protected goToLogin(): void {
    this.navigationService.goToLogin(this.router.url);
  }

  /**
   * После выхода всегда на главную: страница, на которой человек стоял,
   * могла быть доступна только по его прежней роли.
   */
  protected async logout(): Promise<void> {
    try {
      await this.authStore.logout();
      this.navigationService.goHome();
    } catch {
      // об отказе уже сообщил перехватчик, роль осталась прежней
    }
  }
}
