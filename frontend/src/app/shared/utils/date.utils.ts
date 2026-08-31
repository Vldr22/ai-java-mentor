import { IsoDate } from '@interfaces/common-response';

const DATE_PART_LENGTH = 2;

/**
 * Дата в формате «2026-07-11» по местному времени.
 *
 * Через toISOString делать нельзя: он переводит в UTC, и поздним вечером
 * восточнее Гринвича вернулся бы завтрашний день.
 */
export function toIsoDate(date: Date): IsoDate {
  const month = `${date.getMonth() + 1}`.padStart(DATE_PART_LENGTH, '0');
  const day = `${date.getDate()}`.padStart(DATE_PART_LENGTH, '0');

  return `${date.getFullYear()}-${month}-${day}`;
}

/**
 * Дата, отстоящая от сегодняшней на указанное число дней назад.
 */
export function isoDateDaysAgo(days: number): IsoDate {
  const date = new Date();
  date.setDate(date.getDate() - days);

  return toIsoDate(date);
}
