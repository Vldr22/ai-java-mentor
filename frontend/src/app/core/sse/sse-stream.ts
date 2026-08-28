/**
 * Обработчики событий потока.
 * Ровно один из onComplete, onError или onInterrupted вызывается в конце.
 */
export interface SseCallbacks {
  /** Очередной кусок полезной нагрузки. */
  onChunk(chunk: string): void;

  /** Поток штатно завершён. */
  onComplete(sessionCompleted: boolean): void;

  /** Отказ до начала потока или ошибка, присланная сервером. */
  onError(message: string): void;

  /**
   * Соединение прервалось, не дойдя до завершающего события.
   * Обработка на сервере при этом продолжается независимо от доставки.
   */
  onInterrupted(): void;
}

/**
 * Открытый поток. Закрытие прекращает доставку, но не отменяет обработку на сервере.
 */
export interface SseStream {
  close(): void;
}
