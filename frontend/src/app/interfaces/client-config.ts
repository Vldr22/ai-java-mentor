import { ContentType } from '@enums/content-type';
import { LearningMode } from '@enums/learning-mode';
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
 * Ограничения демо-доступа. Режимы без AI-оценки в maxQuestions отсутствуют -
 * для них предела вопросов нет.
 */
export interface DemoLimits {
  sessionLength: SessionLength;
  maxSessionsPerMode: number;
  maxQuestions: Partial<Record<LearningMode, number>>;
}

/**
 * Клиентская конфигурация. Загружается один раз при старте приложения
 * и остаётся неизменной до перезапуска.
 */
export interface ClientConfig {
  maxAnswerLength: number;
  sessionLimits: SessionLimit[];
  demoLimits: DemoLimits;
}
