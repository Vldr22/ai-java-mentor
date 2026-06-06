import {TOPICS, TOPIC_GROUPS, TopicItem, TopicGroup} from '@core/constants/topics.constants';

export function buildTopicGroups(): TopicGroup[] {
  const topicsByCategory = new Map<string, TopicItem[]>();

  for (const topic of TOPICS) {
    if (!topicsByCategory.has(topic.category)) {
      topicsByCategory.set(topic.category, []);
    }
    topicsByCategory.get(topic.category)!.push(topic);
  }

  return TOPIC_GROUPS.map(group => ({
    ...group,
    topics: topicsByCategory.get(group.category) ?? []
  }));
}
