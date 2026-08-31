import { IsoDate } from '@interfaces/common-response';
import { isoDateDaysAgo, toIsoDate } from '@shared/utils/date.utils';

/**
 * Период отчёта. Неделя скользящая, месяц календарный: «сколько потрачено в августе» -
 * осмысленный вопрос, а календарная неделя в среду показывала бы три дня.
 */
export enum UsagePeriod {
  WEEK = 'WEEK',
  MONTH = 'MONTH',
}

export const USAGE_PERIOD_LABELS: Record<UsagePeriod, string> = {
  [UsagePeriod.WEEK]: '7 дней',
  [UsagePeriod.MONTH]: 'Этот месяц',
};

export const USAGE_PERIODS: UsagePeriod[] = Object.values(UsagePeriod);

export const DEFAULT_USAGE_PERIOD = UsagePeriod.WEEK;

const WEEK_DAYS = 7;

/**
 * Границы периода. Оба периода заканчиваются сегодня, поэтому длина в днях
 * однозначно задаёт начало - ей же достраивается календарь в таблице.
 */
export interface UsageDateRange {
  startDate: IsoDate;
  endDate: IsoDate;
  days: number;
}

export function toDateRange(period: UsagePeriod): UsageDateRange {
  const days = period === UsagePeriod.WEEK ? WEEK_DAYS : new Date().getDate();

  return {
    startDate: isoDateDaysAgo(days - 1),
    endDate: toIsoDate(new Date()),
    days,
  };
}

export function isUsagePeriod(value: unknown): value is UsagePeriod {
  return Object.values(UsagePeriod).includes(value as UsagePeriod);
}
