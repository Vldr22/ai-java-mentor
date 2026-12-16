/**
 * Состояние жизненного цикла сессии. Приходит с бэкенда в ответе о сессии
 * и определяет, что страница делает дальше: готовит вопросы, продолжает или показывает итоги.
 */
export enum SessionStatus {
  CREATED = 'CREATED',
  ACTIVE = 'ACTIVE',
  PROCESSING = 'PROCESSING',
  FINISHED = 'FINISHED',
}