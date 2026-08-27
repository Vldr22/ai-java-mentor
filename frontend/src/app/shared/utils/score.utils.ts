import { MAX_SCORE, SCORE_CLASSES, SCORE_THRESHOLDS } from '@constants/score';
import { toPercent } from '@shared/utils/percent.utils';

/**
 * Класс оформления по уровню оценки.
 */
export function getScoreClass(score: number): string {
  if (score >= SCORE_THRESHOLDS.HIGH) {
    return SCORE_CLASSES.HIGH;
  }

  if (score >= SCORE_THRESHOLDS.MID) {
    return SCORE_CLASSES.MID;
  }

  return SCORE_CLASSES.LOW;
}

/**
 * Доля от максимального балла в процентах - для шкал прогресса.
 */
export function toScorePercent(score: number): number {
  return toPercent(score, MAX_SCORE);
}

/**
 * Ответ засчитан полностью. В режиме карточек это соответствует самооценке «знаю».
 */
export function isFullScore(score: number): boolean {
  return score === MAX_SCORE;
}
