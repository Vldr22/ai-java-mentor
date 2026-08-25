import { ContentType } from '@enums/content-type';
import { SessionLength } from '@enums/session-length';

/**
 * Количество вопросов для сочетания длины сессии и типа контента.
 */
export interface SessionLimit {
  length: SessionLength;
  contentType: ContentType;
  maxQuestions: number;
}

/**
 * Клиентская конфигурация. Загружается один раз при старте приложения
 * и остаётся неизменной до перезапуска.
 */
export interface ClientConfig {
  maxAnswerLength: number;
  sessionLimits: SessionLimit[];
}
