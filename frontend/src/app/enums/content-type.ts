/**
 * Тип содержимого вопроса: теория или разбор кода.
 */
export enum ContentType {
  THEORY = 'THEORY',
  CODE_REVIEW = 'CODE_REVIEW',
}

/**
 * Проверяет, что значение - известный тип содержимого.
 * Нужна на границе с внешним миром: адрес страницы правит пользователь.
 */
export function isContentType(value: unknown): value is ContentType {
  return Object.values(ContentType).includes(value as ContentType);
}
