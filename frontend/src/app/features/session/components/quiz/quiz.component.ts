import {ChangeDetectionStrategy, Component, ViewEncapsulation, computed, inject, input, output, signal} from '@angular/core';
import {MarkdownPipe} from '@shared/pipes/markdown.pipe';
import {AiFeedbackResponse, Question} from '@core/models/models';
import {highlightCode} from '@shared/utils/highlight.utils';
import {parseAiFeedback} from '@shared/utils/feedback.utils';
import {getScoreClass} from '@shared/utils/score.utils';
import {ConfigService} from '@core/services/config.service';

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
  readonly isLastQuestion = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly answerValue = signal('');
  protected readonly highlightCode = highlightCode;
  protected readonly maxAnswerLength = inject(ConfigService).maxAnswerLength;

  protected readonly parsedFeedback = computed<AiFeedbackResponse | null>(() =>
    this.isStreaming() ? null : parseAiFeedback(this.streamingText())
  );

  protected readonly feedbackScoreClass = computed(() =>
    this.parsedFeedback() ? getScoreClass(this.parsedFeedback()!.score) : ''
  );
}
