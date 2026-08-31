import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ADMIN_LABELS } from '@pages/admin/admin-labels';

@Component({
  selector: 'ajm-admin-page',
  templateUrl: './admin-page.html',
  styleUrl: './admin-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminPage {
  protected readonly labels = ADMIN_LABELS;
}
