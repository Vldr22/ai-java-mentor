/** Числа от 11 до 19 склоняются особо: «11 вопросов», а не «11 вопрос». */
const TEEN_FROM = 11;
const TEEN_TO = 19;

/** Границы формы для двух-четырёх: «2 вопроса», «22 вопроса». */
const FEW_FROM = 2;
const FEW_TO = 4;

const SINGLE = 1;

/**
 * Склоняет существительное по числу и возвращает его вместе с числом.
 *
 * @param count
 * @param one форма для одного - «вопрос»
 * @param few форма для двух-четырёх - «вопроса»
 * @param many форма для остальных - «вопросов»
 */
export function pluralize(count: number, one: string, few: string, many: string): string {
  return `${count} ${selectForm(count, one, few, many)}`;
}

function selectForm(count: number, one: string, few: string, many: string): string {
  const lastTwoDigits = count % 100;

  if (lastTwoDigits >= TEEN_FROM && lastTwoDigits <= TEEN_TO) {
    return many;
  }

  const lastDigit = count % 10;

  if (lastDigit === SINGLE) {
    return one;
  }

  if (lastDigit >= FEW_FROM && lastDigit <= FEW_TO) {
    return few;
  }

  return many;
}
