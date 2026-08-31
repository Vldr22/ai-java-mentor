import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';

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
