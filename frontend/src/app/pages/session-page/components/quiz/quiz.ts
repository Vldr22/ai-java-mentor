import { ChangeDetectionStrategy, Component, computed, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { SESSION_LABELS } from '@pages/session-page/session-labels';
import { ConfigService } from '@core/services/config.service';
import { Question } from '@interfaces/question';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';
import { Feedback } from '@pages/session-page/components/feedback/feedback';

/**
 * Режим вопросов с развёрнутым ответом: пользователь пишет ответ, модель его оценивает.
 */
@Component({
  selector: 'ajm-quiz',
  templateUrl: './quiz.html',
  styleUrl: './quiz.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Feedback, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule]
})
export class Quiz {
  readonly question = input.required<Question>();
  readonly feedback = input<PartialFeedback | null>(null);
  readonly isStreaming = input<boolean>(false);
  readonly isSubmitting = input<boolean>(false);
  readonly isInterrupted = input<boolean>(false);
  readonly isLastQuestion = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly labels = SESSION_LABELS;
  protected readonly maxAnswerLength = inject(ConfigService).maxAnswerLength;

  protected readonly answer = signal('');

  /** Пока оценки нет, показывается поле ввода. */
  protected readonly isAnswering = computed(() => this.feedback() === null && !this.isStreaming());

  protected readonly canSubmit = computed(() => this.answer().trim().length > 0 && !this.isSubmitting());

  protected readonly submitLabel = computed(() =>
    this.isSubmitting() ? this.labels.SUBMITTING : this.labels.SUBMIT);

  protected readonly nextLabel = computed(() =>
    this.isLastQuestion() ? this.labels.FINISH_SESSION : this.labels.NEXT_QUESTION);

  protected readonly nextIcon = computed(() => this.isLastQuestion() ? 'flag' : 'arrow_forward');

  protected submit(): void {
    if (this.canSubmit()) {
      this.answered.emit(this.answer());
    }
  }
}
