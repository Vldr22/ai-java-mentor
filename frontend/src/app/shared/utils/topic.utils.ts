import { LearningMode, ContentType } from '@core/models/models';
import { TOPICS, TOPIC_GROUPS, TopicItem, TopicGroup } from '@core/constants/topics.constants';

const MODE_CONTENT_TYPE: Record<LearningMode, ContentType> = {
  QUIZ: 'THEORY',
  FLASHCARD: 'THEORY',
  CODE_REVIEW: 'CODE_REVIEW'
};

export function buildTopicGroups(mode: LearningMode = 'QUIZ'): TopicGroup[] {
  const contentType = MODE_CONTENT_TYPE[mode];
  const topicsByCategory = new Map<string, TopicItem[]>();

  for (const topic of TOPICS) {
    if (!topic.contentTypes.includes(contentType)) continue;
    if (!topicsByCategory.has(topic.category)) {
      topicsByCategory.set(topic.category, []);
    }
    topicsByCategory.get(topic.category)!.push(topic);
  }

  return TOPIC_GROUPS
    .map(group => ({ ...group, topics: topicsByCategory.get(group.category) ?? [] }))
    .filter(group => group.topics.length > 0);
}
