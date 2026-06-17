import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ApiService } from '@core/services/api.service';

@Injectable({ providedIn: 'root' })
export class ConfigService {
  private readonly api = inject(ApiService);

  private readonly _maxAnswerLength = signal<number | null>(null);
  readonly maxAnswerLength = this._maxAnswerLength.asReadonly();

  async load(): Promise<void> {
    try {
      const config = await firstValueFrom(this.api.getClientConfig());
      this._maxAnswerLength.set(config.maxAnswerLength);
    } catch (error) {
      console.error('Не удалось загрузить клиентский конфиг', error);
    }
  }
}
