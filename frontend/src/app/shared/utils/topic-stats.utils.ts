import { CONTENT_TYPE_UNITS, SESSION_UNITS } from '@constants/plural-units';
import { TopicStats } from '@interfaces/topic-stats';
import { pluralize } from '@shared/utils/plural.utils';

const SUMMARY_SEPARATOR = ' · ';

/**
 * Краткая сводка по теме: сколько сессий пройдено и сколько работы сделано.
 * Единица работы берётся из самой статистики: в теории это вопросы, в разборе кода - задачи.
 */
export function toStatsSummary(stats: TopicStats): string {
  const units = CONTENT_TYPE_UNITS[stats.contentType];

  const sessions = pluralize(
    stats.totalSessions,
    SESSION_UNITS.one,
    SESSION_UNITS.few,
    SESSION_UNITS.many,
  );
  const answered = pluralize(stats.totalQuestions, units.one, units.few, units.many);

  return `${sessions}${SUMMARY_SEPARATOR}${answered}`;
}
