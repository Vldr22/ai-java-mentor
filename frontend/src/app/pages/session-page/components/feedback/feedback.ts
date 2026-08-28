import {
  ChangeDetectionStrategy,
  Component,
  ViewEncapsulation,
  computed,
  input,
} from '@angular/core';

import { MAX_SCORE } from '@constants/score';
import { ExplanationType } from '@enums/explanation-type';
import { ExplanationBlock } from '@interfaces/answer';
import { FEEDBACK_LABELS } from '@pages/session-page/feedback-labels';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';
import { PartialFeedback } from '@shared/utils/feedback-parser.utils';
import { DEFAULT_CODE_LANGUAGE, highlightCode } from '@shared/utils/highlight.utils';
import { getScoreClass } from '@shared/utils/score.utils';

/**
 * Блок разбора, готовый к показу: код уже подсвечен, язык определён.
 */
interface ExplanationView {
  isCode: boolean;
  content: string;
  language: string;
  highlighted: string;
}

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
  imports: [MarkdownPipe],
})
export class Feedback {
  readonly feedback = input.required<PartialFeedback | null>();
  readonly isStreaming = input<boolean>(false);

  protected readonly labels = FEEDBACK_LABELS;
  protected readonly maxScore = MAX_SCORE;

  protected readonly score = computed(() => this.feedback()?.score ?? null);

  protected readonly scoreClass = computed(() => {
    const score = this.score();

    return score === null ? '' : getScoreClass(score);
  });

  protected readonly verdict = computed(() => this.feedback()?.feedback ?? '');

  /**
   * Подсветка выполняется здесь, а не в разметке: во время генерации проверки
   * изменений идут десятками в секунду, и вызов из шаблона подсвечивал бы
   * весь код заново на каждой из них.
   */
  protected readonly explanation = computed<ExplanationView[]>(
    () => this.feedback()?.explanation.map(toExplanationView) ?? [],
  );

  /**
   * Пока не пришло ничего, кроме пустой оболочки, показывается индикатор ожидания.
   */
  protected readonly isEmpty = computed(
    () => this.score() === null && this.verdict().length === 0 && this.explanation().length === 0,
  );
}

function toExplanationView(block: ExplanationBlock): ExplanationView {
  const isCode = block.type === ExplanationType.CODE;
  const language = block.language ?? DEFAULT_CODE_LANGUAGE;

  return {
    isCode,
    language,
    content: block.content,
    highlighted: isCode ? highlightCode(block.content, language) : '',
  };
}
