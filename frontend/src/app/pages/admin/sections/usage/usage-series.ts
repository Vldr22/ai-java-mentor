import { AiUsage } from '@interfaces/ai-usage';
import { IsoDate } from '@interfaces/common-response';
import { isoDateDaysAgo } from '@shared/utils/date.utils';

/**
 * Дополняет ответ днями без расхода. Бэкенд отдаёт только те дни, по которым есть
 * документ, и в таблице получались бы разрывы; календарь достраивается здесь,
 * потому что это подача, а не данные - выдумывать записи в API незачем.
 *
 * Порядок - от сегодняшнего дня к старым, как и просили у сервера.
 */
export function toContinuousSeries(days: AiUsage[], periodDays: number): AiUsage[] {
  const byDate = new Map(days.map((day) => [day.date, day]));

  return Array.from({ length: periodDays }, (_, daysAgo) => {
    const date = isoDateDaysAgo(daysAgo);

    return byDate.get(date) ?? emptyDay(date);
  });
}

function emptyDay(date: IsoDate): AiUsage {
  return {
    date,
    inputTokens: 0,
    outputTokens: 0,
    cacheCreationTokens: 0,
    cacheReadTokens: 0,
    costCents: 0,
    requestCount: 0,
  };
}
