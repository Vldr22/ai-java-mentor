import { parse } from 'best-effort-json-parser';
import { ExplanationType } from '@enums/explanation-type';
import { AiFeedback, ExplanationBlock } from '@interfaces/answer';

/**
 * Оценка, собранная из ещё не дочитанного потока.
 * Поля появляются по мере генерации, поэтому все они необязательные.
 */
export interface PartialFeedback {
  score: number | null;
  feedback: string;
  explanation: ExplanationBlock[];
}

const EMPTY_FEEDBACK: PartialFeedback = {
  score: null,
  feedback: '',
  explanation: [],
};

/**
 * Разбирает накопленную часть ответа модели.
 * Текст приходит кусками произвольной длины и почти всегда оборван на середине,
 * поэтому обычный разбор здесь не применим: читаем то, что уже пришло.
 */
export function parsePartialFeedback(accumulated: string): PartialFeedback {
  if (accumulated.trim().length === 0) {
    return EMPTY_FEEDBACK;
  }

  const parsed = parse(accumulated) as Partial<AiFeedback> | null;

  if (parsed === null || typeof parsed !== 'object') {
    return EMPTY_FEEDBACK;
  }

  return {
    score: typeof parsed.score === 'number' ? parsed.score : null,
    feedback: typeof parsed.feedback === 'string' ? parsed.feedback : '',
    explanation: toExplanationBlocks(parsed.explanation),
  };
}

/**
 * Оставляет только блоки, которые уже можно показать: у недописанного блока
 * может не быть ни типа, ни содержимого.
 */
function toExplanationBlocks(blocks: unknown): ExplanationBlock[] {
  if (!Array.isArray(blocks)) {
    return [];
  }

  return blocks
    .filter((block): block is ExplanationBlock => isRenderable(block))
    .map((block) => ({
      type: block.type === ExplanationType.CODE ? ExplanationType.CODE : ExplanationType.TEXT,
      content: block.content,
      language: block.language,
    }));
}

function isRenderable(block: unknown): boolean {
  if (block === null || typeof block !== 'object') {
    return false;
  }

  const content = (block as ExplanationBlock).content;

  return typeof content === 'string' && content.length > 0;
}
