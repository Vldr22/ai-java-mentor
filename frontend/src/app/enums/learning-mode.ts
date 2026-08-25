import { ContentType } from '@enums/content-type';

/**
 * Режим обучения.
 */
export enum LearningMode {
  QUIZ = 'QUIZ',
  FLASHCARD = 'FLASHCARD',
  CODE_REVIEW = 'CODE_REVIEW',
}

/**
 * Тип содержимого, с которым работает режим.
 * Зеркалит поле contentType одноимённого перечисления на бэкенде.
 */
const CONTENT_TYPE_BY_MODE: Record<LearningMode, ContentType> = {
  [LearningMode.QUIZ]: ContentType.THEORY,
  [LearningMode.FLASHCARD]: ContentType.THEORY,
  [LearningMode.CODE_REVIEW]: ContentType.CODE_REVIEW,
};

export function contentTypeOf(mode: LearningMode): ContentType {
  return CONTENT_TYPE_BY_MODE[mode];
}
