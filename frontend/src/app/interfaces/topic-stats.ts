import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';

/**
 * Накопленная статистика по теме. Теория и код-ревью считаются раздельно.
 */
export interface TopicStats {
  topicName: TopicName;
  contentType: ContentType;
  totalSessions: number;
  totalQuestions: number;
  averageScore?: number;
  lastPracticedAt?: string;
}
