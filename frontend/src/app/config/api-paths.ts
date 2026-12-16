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

  ADMIN_USAGE: '/admin/ai-usage',
  ADMIN_USAGE_TODAY: '/admin/ai-usage/today',
  ADMIN_ACCESS_KEYS: '/admin/access-keys',

  ADMIN_POOL_STATUS: '/admin/questions/pool-status',

  adminAccessKey: (id: string): string => `/admin/access-keys/${id}`,
  adminTopicQuestions: (topicName: TopicName): string => `/admin/topics/${topicName}/questions`,
  adminQuestion: (id: string): string => `/admin/questions/${id}`,

  session: (sessionId: string): string => `/sessions/${sessionId}`,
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
  START_DATE: 'startDate',
  END_DATE: 'endDate',
  DIRECTION: 'direction',
  SEARCH: 'search',
  SORT_BY: 'sortBy',
  PAGE: 'page',
  SIZE: 'size',
} as const;

/**
 * Направление сортировки - как его понимает Spring Data.
 */
export const SortDirection = {
  ASC: 'ASC',
  DESC: 'DESC',
} as const;

export type SortDirectionValue = (typeof SortDirection)[keyof typeof SortDirection];
