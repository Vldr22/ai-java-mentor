/**
 * Шкала оценки ответа. Балл приходит с бэкенда в диапазоне от нуля до MAX_SCORE.
 */
export const MAX_SCORE = 10;

/**
 * Границы уровней оценки: от какого балла результат считается хорошим и средним.
 */
export const SCORE_THRESHOLDS = {
  HIGH: 8,
  MID: 5,
} as const;

/**
 * Классы оформления по уровню оценки. Сами стили заданы в базовых стилях приложения.
 */
export const SCORE_CLASSES = {
  HIGH: 'score--high',
  MID: 'score--mid',
  LOW: 'score--low',
} as const;
