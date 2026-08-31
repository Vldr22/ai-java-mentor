import { computed, inject } from '@angular/core';
import { signalStore, patchState, withComputed, withMethods, withState } from '@ngrx/signals';
import { firstValueFrom } from 'rxjs';
import { UserRole } from '@enums/user-role';
import { AuthApi } from '@core/http/auth-api';

interface AuthState {
  role: UserRole;
}

/**
 * Пока роль не известна, считаем визитёра гостем: это самое узкое право,
 * поэтому ошибиться в сторону лишнего доступа невозможно.
 */
const initialState: AuthState = {
  role: UserRole.DEMO,
};

export const AuthStore = signalStore(
  { providedIn: 'root' },

  withState(initialState),

  withComputed((store) => ({
    isAuthenticated: computed(() => store.role() !== UserRole.DEMO),
    isAdmin: computed(() => store.role() === UserRole.ADMIN),
  })),

  withMethods((store, authApi = inject(AuthApi)) => ({
    /**
     * Восстанавливает роль при запуске: cookie помечена httpOnly, узнать её можно
     * только запросом. Отказ не прерывает запуск - визитёр останется гостем,
     * а об ошибке сообщит перехватчик.
     */
    async restore(): Promise<void> {
      try {
        const user = await firstValueFrom(authApi.currentUser());
        patchState(store, { role: user.role });
      } catch {
        patchState(store, initialState);
      }
    },

    /**
     * Отказ пробрасывается: страница входа показывает его рядом с полем ключа.
     */
    async login(key: string): Promise<void> {
      const user = await firstValueFrom(authApi.login(key));
      patchState(store, { role: user.role });
    },

    async logout(): Promise<void> {
      await firstValueFrom(authApi.logout());
      patchState(store, initialState);
    },
  })),
);
