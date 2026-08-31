import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { IsoDateTime } from '@interfaces/common-response';

/**
 * Наполнение пула по паре темы и типа контента: сколько вопросов накоплено
 * против лимита из настроек бэкенда.
 */
export interface QuestionPoolStatus {
  topicName: TopicName;
  contentType: ContentType;
  count: number;
  limit: number;
}

/**
 * Вопрос пула в админском просмотре.
 */
export interface PoolQuestion {
  id: string;
  topicName: TopicName;
  contentType: ContentType;
  content: string;
  usedCount: number;
  bestScore: number;
  createdAt: IsoDateTime;
}
