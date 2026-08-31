/**
 * Поле сортировки пула вопросов. Повторяет перечисление бэкенда:
 * других полей он не примет.
 */
export enum QuestionSortBy {
  USED_COUNT = 'USED_COUNT',
  BEST_SCORE = 'BEST_SCORE',
  CREATED_AT = 'CREATED_AT',
}
