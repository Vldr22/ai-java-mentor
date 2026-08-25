/**
 * Заголовки HTTP, используемые при ручных запросах.
 */
export const HttpHeader = {
  CONTENT_TYPE: 'Content-Type',
  ACCEPT: 'Accept',
} as const;

/**
 * Типы содержимого.
 */
export const ContentTypeHeader = {
  JSON: 'application/json',
  EVENT_STREAM: 'text/event-stream',
} as const;

/**
 * Статус, которым браузер обозначает недоступность сервера.
 */
export const NO_CONNECTION_STATUS = 0;

/**
 * Имя ошибки, которую выбрасывает fetch при отмене запроса.
 */
export const ABORT_ERROR_NAME = 'AbortError';
