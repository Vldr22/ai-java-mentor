import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import { AccessKeyStatus } from '@enums/access-key-status';
import { ApiClient } from '@core/http/api-client';
import { AccessKey, CreatedAccessKey } from '@interfaces/access-key';

/**
 * Запросы к ключам доступа. Только для админа.
 */
@Injectable({ providedIn: 'root' })
export class AdminAccessKeyApi {
  private readonly apiClient = inject(ApiClient);

  findAll(): Observable<AccessKey[]> {
    return this.apiClient.get<AccessKey[]>(ApiPath.ADMIN_ACCESS_KEYS);
  }

  /**
   * Сырой ключ в ответе - единственная возможность его увидеть.
   */
  create(description: string): Observable<CreatedAccessKey> {
    return this.apiClient.post<CreatedAccessKey>(ApiPath.ADMIN_ACCESS_KEYS, { description });
  }

  updateStatus(id: string, status: AccessKeyStatus): Observable<void> {
    return this.apiClient.patchNoContent(ApiPath.adminAccessKey(id), { status });
  }
}
