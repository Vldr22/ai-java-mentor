import { computed, inject, Injectable, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ContentType } from '@enums/content-type';
import { SessionLength } from '@enums/session-length';
import { ConfigApi } from '@core/http/config-api';
import { ClientConfig, DemoLimits, SessionLimit } from '@interfaces/client-config';

/** Ключ словаря лимитов: длина сессии вместе с типом содержимого. */
type SessionLimitKey = `${SessionLength}:${ContentType}`;

/**
 * Клиентская конфигурация приложения.
 * Загружается один раз при старте и дальше только читается.
 */
@Injectable({ providedIn: 'root' })
export class ConfigService {
  private readonly configApi = inject(ConfigApi);

  private readonly config = signal<ClientConfig | null>(null);

  /**
   * Лимиты разложены по ключу один раз при загрузке: они не меняются,
   * а спрашивают их на каждое переключение режима.
   */
  private readonly limitsByKey = computed<Map<SessionLimitKey, number>>(() => {
    const sessionLimits = this.config()?.sessionLimits ?? [];

    return new Map(sessionLimits.map((limit) => [toLimitKey(limit), limit.maxQuestions]));
  });

  readonly maxAnswerLength = computed<number | null>(() => this.config()?.maxAnswerLength ?? null);

  readonly demoLimits = computed<DemoLimits | null>(() => this.config()?.demoLimits ?? null);

  /**
   * Загружает конфигурацию до показа первой страницы.
   *
   * Отказ не прерывает запуск - иначе приложение не откроется вовсе.
   * Сообщать об ошибке здесь не нужно: запрос идёт через перехватчик,
   * и уведомление пользователь уже увидел.
   */
  async load(): Promise<void> {
    try {
      this.config.set(await firstValueFrom(this.configApi.load()));
    } catch {
      // состояние остаётся пустым: интерфейс не покажет количество вопросов
    }
  }

  /**
   * Количество вопросов в сессии. Null, если конфигурация не загрузилась -
   * интерфейс в этом случае не показывает количество, а не выдумывает его.
   */
  maxQuestions(length: SessionLength, contentType: ContentType): number | null {
    return this.limitsByKey().get(`${length}:${contentType}`) ?? null;
  }
}

function toLimitKey(limit: SessionLimit): SessionLimitKey {
  return `${limit.length}:${limit.contentType}`;
}
