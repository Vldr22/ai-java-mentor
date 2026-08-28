import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AppIcon } from '@constants/icons';
import { Feedback } from '@pages/session-page/components/feedback/feedback';
import { SESSION_LABELS } from '@pages/session-page/session-labels';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';

/**
 * Оболочка ответа для режимов, где работу оценивает модель.
 *
 * Ведёт три состояния: ввод ответа, генерация оценки, готовая оценка с переходом дальше.
 * Способ ввода задаёт режим - он проецируется внутрь, поэтому редактор кода
 * встанет на место обычного поля без изменений здесь.
 */
@Component({
  selector: 'ajm-answer-shell',
  templateUrl: './answer-shell.html',
  styleUrl: './answer-shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Feedback, MatButtonModule, MatIconModule],
})
export class AnswerShell {
  readonly feedback = input<PartialFeedback | null>(null);
  readonly isStreaming = input<boolean>(false);
  readonly isLastQuestion = input<boolean>(false);

  readonly next = output<void>();

  protected readonly icons = AppIcon;

  /** Пока оценки нет и она не генерируется, показывается ввод. */
  protected readonly isAnswering = computed(() => this.feedback() === null && !this.isStreaming());

  protected readonly nextLabel = computed(() =>
    this.isLastQuestion() ? SESSION_LABELS.FINISH_SESSION : SESSION_LABELS.NEXT_QUESTION,
  );

  protected readonly nextIcon = computed(() =>
    this.isLastQuestion() ? this.icons.FINISH_SESSION : this.icons.NEXT,
  );
}
