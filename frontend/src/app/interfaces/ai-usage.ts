import { IsoDate } from '@interfaces/common-response';

/**
 * Расход на AI за один день. Стоимость приходит в центах и бывает дробной:
 * цена считается за миллион токенов, поэтому один запрос стоит доли цента.
 */
export interface AiUsage {
  date: IsoDate;
  inputTokens: number;
  outputTokens: number;
  cacheCreationTokens: number;
  cacheReadTokens: number;
  costCents: number;
  requestCount: number;
}
