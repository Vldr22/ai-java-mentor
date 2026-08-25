import { ContentType } from '@enums/content-type';

/**
 * Вопрос, выданный в сессию.
 */
export interface Question {
  questionId: string;
  content: string;
  contentType: ContentType;

  /** Эталонный ответ; приходит только в режиме карточек. */
  referenceAnswer?: string;
}
