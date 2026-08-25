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
  status: string;
  problemDetail?: ProblemDetail;
  timestamp: string;
}
