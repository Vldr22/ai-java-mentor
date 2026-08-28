import { environment } from '@env/environment';

/**
 * Полный адрес эндпоинта.
 * Транспорта два - HttpClient и fetch для потока, - а правило построения адреса одно.
 */
export function toApiUrl(path: string): string {
  return `${environment.apiUrl}${path}`;
}
