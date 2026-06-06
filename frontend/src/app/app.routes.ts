import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/home/home').then(m => m.HomeComponent)
  },
  {
    path: 'session/:id',
    loadComponent: () => import('./features/session/session').then(m => m.SessionComponent)
  },
  {
    path: 'stats/:topicName',
    loadComponent: () => import('./features/stats/stats').then(m => m.StatsComponent)
  },
  {
    path: '**',
    redirectTo: ''
  }
];
