import { ResponseStatus } from '@enums/response-status';

/**
 * Момент времени в формате ISO 8601 - в таком виде даты приходят с бэкенда.
 */
export type IsoDateTime = string;

/**
 * Календарная дата в формате ISO 8601 - «2026-07-11».
 */
export type IsoDate = string;

/**
 * Описание ошибки в формате RFC 7807.
 */
export interface ProblemDetail {
  title?: string;
  detail?: string;
  status?: number;
}

/**
 * Единая обёртка ответов API: полезная нагрузка лежит в data,
 * при ошибке заполняется problemDetail.
 */
export interface CommonResponse<T> {
  data: T;
  status: ResponseStatus;
  problemDetail?: ProblemDetail;
  timestamp: IsoDateTime;
}
