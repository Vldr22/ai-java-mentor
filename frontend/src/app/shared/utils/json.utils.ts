/**
 * Разбирает JSON, полученный извне. Если разобрать не удалось,
 * возвращает запасное значение - вызывающему коду не нужно проверять результат.
 */
export function parseJsonOr<T>(text: string, fallback: T): T {
  try {
    return JSON.parse(text) as T;
  } catch {
    return fallback;
  }
}
