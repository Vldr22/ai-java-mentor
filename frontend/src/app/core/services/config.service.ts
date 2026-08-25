import { computed, inject, Injectable, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ContentType } from '@enums/content-type';
import { SessionLength } from '@enums/session-length';
import { ConfigApi } from '@core/http/config-api';
import { ClientConfig } from '@interfaces/client-config';

/**
 * Клиентская конфигурация приложения.
 * Загружается один раз при старте и дальше только читается.
 */
@Injectable({ providedIn: 'root' })
export class ConfigService {
  private readonly configApi = inject(ConfigApi);

  private readonly config = signal<ClientConfig | null>(null);

  readonly maxAnswerLength = computed<number | null>(() => this.config()?.maxAnswerLength ?? null);

  async load(): Promise<void> {
    try {
      this.config.set(await firstValueFrom(this.configApi.load()));
    } catch (error) {
      console.error('Не удалось загрузить клиентский конфиг', error);
    }
  }

  /**
   * Количество вопросов в сессии. Null, если конфигурация не загрузилась -
   * интерфейс в этом случае не показывает количество, а не выдумывает его.
   */
  maxQuestions(length: SessionLength, contentType: ContentType): number | null {
    const limit = this.config()?.sessionLimits
      .find(sessionLimit => sessionLimit.length === length && sessionLimit.contentType === contentType);

    return limit?.maxQuestions ?? null;
  }
}
