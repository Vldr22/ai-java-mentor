import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  input,
  linkedSignal,
  output,
} from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { AppIcon } from '@constants/icons';
import { ConfigService } from '@core/services/config.service';
import { SESSION_LABELS } from '@pages/session-page/session-labels';

/**
 * Поле ответа с кнопкой отправки. Общее для всех режимов, где пользователь пишет текст;
 * различия режимов задаются подсказкой и подписью кнопки.
 */
@Component({
  selector: 'ajm-answer-input',
  templateUrl: './answer-input.html',
  styleUrl: './answer-input.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule],
})
export class AnswerInput {
  /** Смена вопроса очищает поле - иначе в нём остаётся прошлый ответ. */
  readonly questionId = input.required<string>();

  readonly placeholder = input.required<string>();
  readonly submitLabel = input.required<string>();
  readonly isSubmitting = input<boolean>(false);

  readonly submitted = output<string>();

  protected readonly icons = AppIcon;
  protected readonly maxAnswerLength = inject(ConfigService).maxAnswerLength;

  protected readonly answer = linkedSignal<string, string>({
    source: () => this.questionId(),
    computation: () => '',
  });

  protected readonly canSubmit = computed(
    () => this.answer().trim().length > 0 && !this.isSubmitting(),
  );

  protected readonly buttonLabel = computed(() =>
    this.isSubmitting() ? SESSION_LABELS.SUBMITTING : this.submitLabel(),
  );

  protected submit(): void {
    if (this.canSubmit()) {
      this.submitted.emit(this.answer());
    }
  }
}
