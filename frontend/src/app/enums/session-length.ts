/**
 * Длина сессии. Количество вопросов задаётся на бэкенде
 * и приходит в клиентской конфигурации.
 */
export enum SessionLength {
  SHORT = 'SHORT',
  MEDIUM = 'MEDIUM',
  LONG = 'LONG',
}

/**
 * Проверяет, что значение - известная длина сессии.
 * Нужна на границе с внешним миром: длина приходит вместе с переходом на страницу.
 */
export function isSessionLength(value: unknown): value is SessionLength {
  return Object.values(SessionLength).includes(value as SessionLength);
}
