/**
 * Постраничный ответ API: элементы страницы и метаданные для пагинатора.
 */
export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
