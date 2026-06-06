import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { Question, AnswerResponse } from '@core/models/models';
import { getScoreColor } from '@shared/utils/score.utils';

@Component({
  selector: 'ajm-quiz',
  templateUrl: './quiz.component.html',
  styleUrl: './quiz.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [FormsModule, MarkdownPipe]
})
export class QuizComponent {
  readonly question = input.required<Question>();
  readonly answer = input<AnswerResponse | null>(null);
  readonly isSubmitting = input<boolean>(false);

  readonly answered = output<string>();
  readonly next = output<void>();

  protected readonly answerValue = signal('');
  protected readonly getScoreColor = getScoreColor;
}
