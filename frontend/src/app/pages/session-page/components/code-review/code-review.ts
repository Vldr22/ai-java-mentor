import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { Question } from '@interfaces/question';
import { AnswerInput } from '@pages/session-page/components/answer-input/answer-input';
import { AnswerShell } from '@pages/session-page/components/answer-shell/answer-shell';
import { CODE_REVIEW_LABELS } from '@pages/session-page/components/code-review/code-review-labels';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';

/**
 * Режим разбора кода: вместо вопроса показывается фрагмент, пользователь описывает
 * найденные проблемы, оценку даёт модель.
 */
@Component({
  selector: 'ajm-code-review',
  templateUrl: './code-review.html',
  styleUrl: './code-review.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [AnswerInput, AnswerShell, MarkdownPipe],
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
}
