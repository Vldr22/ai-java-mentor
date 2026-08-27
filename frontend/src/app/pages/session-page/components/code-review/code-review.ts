import { ChangeDetectionStrategy, Component, computed, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { CODE_REVIEW_LABELS } from '@pages/session-page/components/code-review/code-review-labels';
import { SESSION_LABELS } from '@pages/session-page/session-labels';
import { ConfigService } from '@core/services/config.service';
import { Question } from '@interfaces/question';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';
import { Feedback } from '@pages/session-page/components/feedback/feedback';

/**
 * Режим разбора кода: вместо вопроса показывается фрагмент, пользователь описывает
 * найденные проблемы, оценку даёт модель.
 */
@Component({
  selector: 'ajm-code-review',
  templateUrl: './code-review.html',
  styleUrl: './code-review.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Feedback, MarkdownPipe, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule]
})
export class CodeReview {
  readonly question = input.required<Question>();
  readonly feedback = input<PartialFeedback | null>(null);
  readonly isStreaming = input<boolean>(false);
  readonly isSubmitting = input<boolean>(false);
  readonly isLastQuestion = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly labels = CODE_REVIEW_LABELS;
  protected readonly sessionLabels = SESSION_LABELS;
  protected readonly maxAnswerLength = inject(ConfigService).maxAnswerLength;

  protected readonly review = signal('');

  protected readonly isReviewing = computed(() => this.feedback() === null && !this.isStreaming());

  protected readonly canSubmit = computed(() => this.review().trim().length > 0 && !this.isSubmitting());

  protected readonly submitLabel = computed(() =>
    this.isSubmitting() ? this.sessionLabels.SUBMITTING : this.labels.SUBMIT);

  protected readonly nextLabel = computed(() =>
    this.isLastQuestion() ? this.sessionLabels.FINISH_SESSION : this.sessionLabels.NEXT_QUESTION);

  protected readonly nextIcon = computed(() => this.isLastQuestion() ? 'flag' : 'arrow_forward');

  protected submit(): void {
    if (this.canSubmit()) {
      this.answered.emit(this.review());
    }
  }
}
