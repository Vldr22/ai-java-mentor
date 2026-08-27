import { ChangeDetectionStrategy, Component, ViewEncapsulation, computed, input } from '@angular/core';
import { ExplanationType } from '@enums/explanation-type';
import { FEEDBACK_LABELS } from '@pages/session-page/feedback-labels';
import { MAX_SCORE } from '@constants/score';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';
import { highlightCode } from '@shared/utils/highlight.utils';
import { getScoreClass } from '@shared/utils/score.utils';

/**
 * Показывает оценку ответа. Пригодна как для готовой оценки, так и для той,
 * что ещё дописывается: поля появляются по мере генерации.
 */
@Component({
  selector: 'ajm-feedback',
  templateUrl: './feedback.html',
  styleUrl: './feedback.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  encapsulation: ViewEncapsulation.None,
  imports: [MarkdownPipe]
})
export class Feedback {
  readonly feedback = input.required<PartialFeedback | null>();
  readonly isStreaming = input<boolean>(false);

  protected readonly labels = FEEDBACK_LABELS;
  protected readonly maxScore = MAX_SCORE;
  protected readonly explanationType = ExplanationType;
  protected readonly highlightCode = highlightCode;

  protected readonly score = computed(() => this.feedback()?.score ?? null);

  protected readonly scoreClass = computed(() => {
    const score = this.score();

    return score === null ? '' : getScoreClass(score);
  });

  protected readonly verdict = computed(() => this.feedback()?.feedback ?? '');

  protected readonly explanation = computed(() => this.feedback()?.explanation ?? []);

  /**
   * Пока не пришло ничего, кроме пустой оболочки, показывается индикатор ожидания.
   */
  protected readonly isEmpty = computed(() =>
    this.score() === null && this.verdict().length === 0 && this.explanation().length === 0);
}
