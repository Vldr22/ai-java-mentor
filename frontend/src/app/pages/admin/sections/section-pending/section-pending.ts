import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ADMIN_LABELS } from '@pages/admin/admin-labels';

/**
 * Временная заглушка раздела. Заменяется по мере готовности разделов;
 * нужна, чтобы вкладки вели на существующие маршруты уже сейчас.
 */
@Component({
  selector: 'ajm-section-pending',
  template: `<p class="section-pending">{{ labels.SECTION_PENDING }}</p>`,
  styles: `
    .section-pending {
      padding: var(--block-padding) 0;
      color: var(--muted);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SectionPending {
  protected readonly labels = ADMIN_LABELS;
}
