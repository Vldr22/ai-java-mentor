/**
 * Имена событий потока оценки. Задаются бэкендом; событие без имени -
 * это очередной кусок полезной нагрузки.
 */
export const SseEventName = {
  COMPLETE: 'complete',
  ERROR: 'error',
} as const;
