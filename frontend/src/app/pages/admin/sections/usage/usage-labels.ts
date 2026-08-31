/**
 * Подписи раздела расхода.
 */
export const USAGE_LABELS = {
  TODAY: 'Сегодня',
  REQUESTS: 'Запросов',
  INPUT_TOKENS: 'Входные',
  OUTPUT_TOKENS: 'Выходные',
  CACHE_CREATED: 'Кэш создан',
  CACHE_READ: 'Кэш прочитан',
  COST: 'Стоимость',
  DATE: 'Дата',
  PERIOD_GROUP: 'Период отчёта',
  TODAY_EMPTY: 'Сегодня модель не вызывалась.',
  EMPTY: 'За выбранный период модель не вызывалась.',
  TOTAL: 'Итого за период',
} as const;

/**
 * Колонки таблицы по дням в порядке отображения.
 */
export const USAGE_COLUMNS = [
  'date',
  'requestCount',
  'inputTokens',
  'outputTokens',
  'cacheCreationTokens',
  'cacheReadTokens',
  'costCents',
] as const;
