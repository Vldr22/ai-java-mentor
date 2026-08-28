import { LearningMode } from '@enums/learning-mode';

/**
 * Сообщения о нарушенном порядке вызовов внутри приложения.
 * Пользователю не показываются - это сигнал разработчику о сломанном сценарии,
 * поэтому они отделены от сообщений об ошибках запросов.
 */
export const InternalError = {
  SESSION_NOT_INITIALIZED: 'Сессия не инициализирована',

  modeWithoutStreaming: (mode: LearningMode): string =>
    `Режим ${mode} не отправляет ответ на оценку модели`,
} as const;
