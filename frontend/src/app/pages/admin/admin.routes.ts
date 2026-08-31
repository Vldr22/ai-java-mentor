import { Routes } from '@angular/router';
import { AdminRoute, RouteParam } from '@config/routes';

/**
 * Разделы живут отдельными адресами: на раздел можно дать ссылку, и перезагрузка
 * возвращает туда же, а не на первую вкладку.
 */
export const adminRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('@pages/admin/admin-page').then((m) => m.AdminPage),
    children: [
      {
        path: '',
        redirectTo: AdminRoute.USAGE,
        pathMatch: 'full',
      },
      {
        path: AdminRoute.USAGE,
        loadComponent: () =>
          import('@pages/admin/sections/usage/usage-section').then((m) => m.UsageSection),
      },
      {
        path: AdminRoute.KEYS,
        loadComponent: () =>
          import('@pages/admin/sections/keys/keys-section').then((m) => m.KeysSection),
      },
      {
        path: AdminRoute.QUESTIONS,
        loadComponent: () =>
          import('@pages/admin/sections/questions/questions-section').then(
            (m) => m.QuestionsSection,
          ),
      },
      {
        path: `${AdminRoute.QUESTIONS}/:${RouteParam.TOPIC_NAME}`,
        loadComponent: () =>
          import('@pages/admin/sections/questions/topic-questions/topic-questions').then(
            (m) => m.TopicQuestions,
          ),
      },
    ],
  },
];
