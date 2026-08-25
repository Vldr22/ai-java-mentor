import { HttpContext, HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { CommonResponse } from '@interfaces/common-response';
import { environment } from '@env/environment';

/**
 * Параметры запроса: строка запроса и контекст, например признак тихой обработки ошибок.
 */
interface RequestOptions {
  params?: HttpParams;
  context?: HttpContext;
}

/**
 * Транспорт REST API: подставляет базовый адрес и разворачивает обёртку CommonResponse,
 * чтобы вызывающий код работал с полезной нагрузкой напрямую.
 */
@Injectable({ providedIn: 'root' })
export class ApiClient {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl;

  get<T>(path: string, options: RequestOptions = {}): Observable<T> {
    return this.unwrap(this.http.get<CommonResponse<T>>(this.toUrl(path), options));
  }

  post<T>(path: string, body: unknown = {}, options: RequestOptions = {}): Observable<T> {
    return this.unwrap(this.http.post<CommonResponse<T>>(this.toUrl(path), body, options));
  }

  private toUrl(path: string): string {
    return `${this.baseUrl}${path}`;
  }

  private unwrap<T>(response: Observable<CommonResponse<T>>): Observable<T> {
    return response.pipe(map(commonResponse => commonResponse.data));
  }
}
