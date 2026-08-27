import { ChangeDetectionStrategy, Component, computed, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AppIcon } from '@constants/icons';
import { SelfEvaluation } from '@enums/self-evaluation';
import { FLASHCARD_LABELS } from '@pages/session-page/components/flashcard/flashcard-labels';
import { Question } from '@interfaces/question';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';

/**
 * Режим карточек: пользователь вспоминает ответ, сверяется с эталоном и оценивает себя сам.
 * Модель здесь не участвует.
 */
@Component({
  selector: 'ajm-flashcard',
  templateUrl: './flashcard.html',
  styleUrl: './flashcard.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MarkdownPipe, MatButtonModule, MatIconModule],
})
export class Flashcard {
  readonly question = input.required<Question>();
  readonly isSubmitting = input<boolean>(false);

  readonly evaluated = output<SelfEvaluation>();

  protected readonly labels = FLASHCARD_LABELS;
  protected readonly icons = AppIcon;
  protected readonly selfEvaluation = SelfEvaluation;

  protected readonly isRevealed = signal(false);

  /**
   * Эталон появляется не сразу: его накапливают удачные ответы в режиме вопросов.
   */
  protected readonly referenceAnswer = computed(
    () => this.question().referenceAnswer ?? this.labels.NO_REFERENCE_ANSWER,
  );

  protected revealAnswer(): void {
    this.isRevealed.set(true);
  }
}
