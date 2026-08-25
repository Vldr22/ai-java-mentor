import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import { ApiClient } from '@core/http/api-client';
import { ClientConfig } from '@interfaces/client-config';

/**
 * Запрос клиентской конфигурации.
 */
@Injectable({ providedIn: 'root' })
export class ConfigApi {
  private readonly apiClient = inject(ApiClient);

  load(): Observable<ClientConfig> {
    return this.apiClient.get<ClientConfig>(ApiPath.CONFIG);
  }
}
