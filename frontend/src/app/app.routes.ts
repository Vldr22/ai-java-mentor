import { Routes } from '@angular/router';
import { AppRoute, RouteParam } from '@config/routes';
import { adminGuard } from '@core/guards/admin.guard';

/**
 * Страница сессии и вход идут мимо оболочки: у сессии свой экран во весь рост,
 * а на входе управление учётной записью было бы лишним.
 */
export const routes: Routes = [
  {
    path: `${AppRoute.SESSION}/:${RouteParam.SESSION_ID}`,
    loadComponent: () => import('./pages/session-page/session-page').then((m) => m.SessionPage),
  },
  {
    path: AppRoute.LOGIN,
    loadComponent: () => import('./pages/login-page/login-page').then((m) => m.LoginPage),
  },
  {
    path: '',
    loadComponent: () => import('./layout/app-shell/app-shell').then((m) => m.AppShell),
    children: [
      {
        path: AppRoute.HOME,
        loadComponent: () => import('./pages/home-page/home-page').then((m) => m.HomePage),
      },
      {
        path: `${AppRoute.STATS}/:${RouteParam.TOPIC_NAME}`,
        loadComponent: () => import('./pages/stats-page/stats-page').then((m) => m.StatsPage),
      },
      {
        path: AppRoute.ADMIN,
        canActivate: [adminGuard],
        loadChildren: () => import('./pages/admin/admin.routes').then((m) => m.adminRoutes),
      },
    ],
  },
  {
    path: AppRoute.WILDCARD,
    redirectTo: AppRoute.HOME,
  },
];
