import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

@Component({
  selector: 'ajm-confirm-dialog',
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ConfirmDialogComponent {
  readonly title = input<string>('Подтверждение');
  readonly message = input.required<string>();
  readonly confirmLabel = input<string>('Подтвердить');
  readonly cancelLabel = input<string>('Отмена');

  readonly confirmed = output<void>();
  readonly cancelled = output<void>();
}
