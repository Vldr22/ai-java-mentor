import { TopicName } from '@enums/topic-name';

/**
 * Пути REST API. Собраны в одном месте, чтобы адреса не расползались по сервисам.
 */
export const ApiPath = {
  CONFIG: '/config',
  SESSIONS: '/sessions',
  TOPIC_STATS: '/topics/stats',

  LOGIN: '/auth/login',
  LOGOUT: '/auth/logout',
  CURRENT_USER: '/auth/me',

  prepareSession: (sessionId: string): string => `/sessions/${sessionId}/prepare`,
  nextQuestion: (sessionId: string): string => `/sessions/${sessionId}/next-question`,
  answers: (sessionId: string): string => `/sessions/${sessionId}/answers`,
  answersStream: (sessionId: string): string => `/sessions/${sessionId}/answers/stream`,
  finishSession: (sessionId: string): string => `/sessions/${sessionId}/finish`,
  topicStats: (topicName: TopicName): string => `/topics/${topicName}/stats`,
} as const;

/**
 * Параметры запросов.
 */
export const ApiParam = {
  CONTENT_TYPE: 'contentType',
} as const;
