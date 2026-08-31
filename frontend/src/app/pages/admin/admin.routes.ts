import { Routes } from '@angular/router';

/**
 * Маршруты панели. Разделы (расход, ключи доступа, пул вопросов) добавляются сюда
 * соседними записями - вкладки появятся вместе с ними.
 */
export const adminRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('@pages/admin/admin-page').then((m) => m.AdminPage),
  },
];
