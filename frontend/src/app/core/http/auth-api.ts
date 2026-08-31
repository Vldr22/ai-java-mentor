import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import { ApiClient } from '@core/http/api-client';
import { silentErrors } from '@core/http/http-context';
import { CurrentUser } from '@interfaces/current-user';

/**
 * Запросы аутентификации. Токен ездит в cookie, поэтому наружу возвращается только роль.
 */
@Injectable({ providedIn: 'root' })
export class AuthApi {
  private readonly apiClient = inject(ApiClient);

  /**
   * Отказ показывает страница входа рядом с полем ключа, поэтому всплывающее
   * уведомление здесь только мешало бы.
   */
  login(key: string): Observable<CurrentUser> {
    return this.apiClient.post<CurrentUser>(ApiPath.LOGIN, { key }, { context: silentErrors() });
  }

  currentUser(): Observable<CurrentUser> {
    return this.apiClient.get<CurrentUser>(ApiPath.CURRENT_USER);
  }

  logout(): Observable<void> {
    return this.apiClient.postNoContent(ApiPath.LOGOUT);
  }
}
