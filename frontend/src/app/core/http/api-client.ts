import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { CommonResponse } from '@interfaces/common-response';
import { environment } from '@env/environment';

/**
 * Транспорт REST API: подставляет базовый адрес и разворачивает обёртку CommonResponse,
 * чтобы вызывающий код работал с полезной нагрузкой напрямую.
 */
@Injectable({ providedIn: 'root' })
export class ApiClient {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl;

  get<T>(path: string, params?: HttpParams): Observable<T> {
    return this.unwrap(this.http.get<CommonResponse<T>>(this.toUrl(path), { params }));
  }

  post<T>(path: string, body: unknown = {}): Observable<T> {
    return this.unwrap(this.http.post<CommonResponse<T>>(this.toUrl(path), body));
  }

  private toUrl(path: string): string {
    return `${this.baseUrl}${path}`;
  }

  private unwrap<T>(response: Observable<CommonResponse<T>>): Observable<T> {
    return response.pipe(map(commonResponse => commonResponse.data));
  }
}
