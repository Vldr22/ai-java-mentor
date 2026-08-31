import { Routes } from '@angular/router';
import { AppRoute, RouteParam } from '@config/routes';

export const routes: Routes = [
  {
    path: AppRoute.HOME,
    loadComponent: () => import('./pages/home-page/home-page').then((m) => m.HomePage),
  },
  {
    path: `${AppRoute.SESSION}/:${RouteParam.SESSION_ID}`,
    loadComponent: () => import('./pages/session-page/session-page').then((m) => m.SessionPage),
  },
  {
    path: `${AppRoute.STATS}/:${RouteParam.TOPIC_NAME}`,
    loadComponent: () => import('./pages/stats-page/stats-page').then((m) => m.StatsPage),
  },
  {
    path: AppRoute.LOGIN,
    loadComponent: () => import('./pages/login-page/login-page').then((m) => m.LoginPage),
  },
  {
    path: AppRoute.WILDCARD,
    redirectTo: AppRoute.HOME,
  },
];
