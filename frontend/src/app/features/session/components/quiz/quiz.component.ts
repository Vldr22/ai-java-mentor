import { ChangeDetectionStrategy, Component, ViewEncapsulation, computed, input, output, signal } from '@angular/core';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { AiFeedbackResponse, Question } from '@core/models/models';
import { getScoreColor } from '@shared/utils/score.utils';
import { highlightCode } from '@shared/utils/highlight.utils';

@Component({
  selector: 'ajm-quiz',
  templateUrl: './quiz.component.html',
  styleUrl: './quiz.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  encapsulation: ViewEncapsulation.None,
  imports: [MarkdownPipe]
})
export class QuizComponent {
  readonly question = input.required<Question>();
  readonly streamingText = input<string>('');
  readonly isStreaming = input<boolean>(false);
  readonly isSubmitting = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly answerValue = signal('');
  protected readonly getScoreColor = getScoreColor;
  protected readonly highlightCode = highlightCode;

  protected readonly parsedFeedback = computed<AiFeedbackResponse | null>(() => {
    if (this.isStreaming() || !this.streamingText()) return null;
    try {
      const cleaned = this.streamingText()
        .replace(/```json\s*/g, '')
        .replace(/```\s*$/g, '')
        .trim();
      return JSON.parse(cleaned) as AiFeedbackResponse;
    } catch {
      return null;
    }
  });
}
