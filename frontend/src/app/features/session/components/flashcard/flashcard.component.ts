import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { Question, SelfEvaluation } from '@core/models/models';

const SELF_EVALUATION = {
  KNOWN: 'KNOWN' as SelfEvaluation,
  UNKNOWN: 'UNKNOWN' as SelfEvaluation
};

@Component({
  selector: 'ajm-flashcard',
  templateUrl: './flashcard.component.html',
  styleUrl: './flashcard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MarkdownPipe]
})

export class FlashcardComponent {
  readonly question = input.required<Question>();
  readonly isSubmitting = input<boolean>(false);

  readonly evaluated = output<SelfEvaluation>();

  protected readonly isRevealed = signal(false);

  protected readonly SelfEvaluation = SELF_EVALUATION;

  protected revealAnswer(): void {
    this.isRevealed.set(true);
  }
}
