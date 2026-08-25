import { HttpContext, HttpContextToken } from '@angular/common/http';

/**
 * Признак запроса, ошибки которого не показываются пользователю.
 * Ставится там, где отсутствие данных - штатная ситуация, а не сбой:
 * например, по теме ещё нет накопленной статистики.
 */
export const SILENT_ERRORS = new HttpContextToken<boolean>(() => false);

export function silentErrors(): HttpContext {
  return new HttpContext().set(SILENT_ERRORS, true);
}
