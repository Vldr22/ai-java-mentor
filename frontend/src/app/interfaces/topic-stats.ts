import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { IsoDateTime } from '@interfaces/common-response';

/**
 * Накопленная статистика по теме. Теория и код-ревью считаются раздельно.
 */
export interface TopicStats {
  topicName: TopicName;
  contentType: ContentType;
  totalSessions: number;
  totalQuestions: number;
  averageScore?: number;
  lastPracticedAt?: IsoDateTime;
}
