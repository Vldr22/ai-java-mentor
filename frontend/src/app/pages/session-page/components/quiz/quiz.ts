import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { Question } from '@interfaces/question';
import { AnswerInput } from '@pages/session-page/components/answer-input/answer-input';
import { AnswerShell } from '@pages/session-page/components/answer-shell/answer-shell';
import { SESSION_LABELS } from '@pages/session-page/session-labels';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';

/**
 * Режим вопросов с развёрнутым ответом: пользователь пишет ответ, модель его оценивает.
 */
@Component({
  selector: 'ajm-quiz',
  templateUrl: './quiz.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [AnswerInput, AnswerShell],
})
export class Quiz {
  readonly question = input.required<Question>();
  readonly feedback = input<PartialFeedback | null>(null);
  readonly isStreaming = input<boolean>(false);
  readonly isSubmitting = input<boolean>(false);
  readonly isLastQuestion = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly labels = SESSION_LABELS;
}
