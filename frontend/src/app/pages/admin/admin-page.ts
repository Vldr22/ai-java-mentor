import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { AppIcon } from '@constants/icons';
import { NavigationService } from '@core/services/navigation.service';
import { ADMIN_LABELS } from '@pages/admin/admin-labels';
import { ADMIN_SECTIONS } from '@pages/admin/admin-sections';

@Component({
  selector: 'ajm-admin-page',
  templateUrl: './admin-page.html',
  styleUrl: './admin-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    RouterLink,
    RouterLinkActive,
    RouterOutlet,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
  ],
})
export class AdminPage {
  private readonly navigationService = inject(NavigationService);

  protected readonly labels = ADMIN_LABELS;
  protected readonly icons = AppIcon;
  protected readonly sections = ADMIN_SECTIONS;

  protected goHome(): void {
    this.navigationService.goHome();
  }
}
