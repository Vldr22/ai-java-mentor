/**
 * Заголовки HTTP, задаваемые вручную - там, где запрос идёт мимо HttpClient.
 */
export const HttpHeader = {
  CONTENT_TYPE: 'Content-Type',
  ACCEPT: 'Accept',
} as const;

/**
 * Значения заголовков Content-Type и Accept.
 */
export const ContentTypeHeader = {
  JSON: 'application/json',
  EVENT_STREAM: 'text/event-stream',
} as const;
