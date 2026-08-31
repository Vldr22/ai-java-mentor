import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { errorInterceptor } from '@core/interceptors/error.interceptor';
import { AuthStore } from '@core/services/auth-store';
import { ConfigService } from '@core/services/config.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([errorInterceptor])),
    provideAppInitializer(() => loadStartupState()),
  ],
};

/**
 * Настройки и роль загружаются до показа первой страницы и параллельно друг другу:
 * без роли проверка доступа увидела бы гостя вместо владельца, а ожидание
 * двух запросов подряд задержало бы запуск вдвое.
 */
async function loadStartupState(): Promise<void> {
  const configService = inject(ConfigService);
  const authStore = inject(AuthStore);

  await Promise.all([configService.load(), authStore.restore()]);
}
