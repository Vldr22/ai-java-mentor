import { IsoDate, IsoDateTime } from '@interfaces/common-response';

/** Длина даты в ISO: «2026-07-11». */
const ISO_DATE_LENGTH = 10;

const NUMBER_FORMAT = new Intl.NumberFormat('ru-RU');

/** Знаков после запятой в стоимости: цена запроса измеряется долями цента. */
const COST_FRACTION_DIGITS = 2;

const ISO_DATE_PARTS = 3;

/**
 * Разделяет разряды: «1 234 567». Токены исчисляются миллионами,
 * без разделителей число не прочитать.
 */
export function formatTokens(tokens: number): string {
  return NUMBER_FORMAT.format(tokens);
}

/**
 * Стоимость в центах, а не в долларах: суточный бюджет измеряется десятками центов,
 * и в долларах всё превратилось бы в «$0.00».
 */
export function formatCents(cents: number): string {
  return `${cents.toFixed(COST_FRACTION_DIGITS)} ¢`;
}

/**
 * «2026-07-11» -> «11.07.2026». Год нужен: период может пересечь его границу.
 */
export function formatIsoDate(date: IsoDate): string {
  const parts = date.split('-');

  if (parts.length !== ISO_DATE_PARTS) {
    return date;
  }

  const [year, month, day] = parts;

  return `${day}.${month}.${year}`;
}

/**
 * Момент времени показывается датой: время создания ключа не несёт смысла.
 */
export function formatIsoDateTime(value: IsoDateTime): string {
  return formatIsoDate(value.slice(0, ISO_DATE_LENGTH));
}
