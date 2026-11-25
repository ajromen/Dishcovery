import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth/guard';

export const routes: Routes = [
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },
  {
    path: 'home',
    canActivate: [authGuard], // shouldn't be guarded remove when home is not test only
    loadComponent: () => import('./features/home/home').then((m) => m.Home),
  },
  {
    path: 'admin/:category',
    canActivate: [authGuard],
    loadComponent: () => import('./features/administration/category-editor/category-editor').then((m) => m.CategoryEditor),
  },
  {
    path: 'admin',
    canActivate: [authGuard],
    loadComponent: () => import('./features/administration/administration').then((m) => m.Administration),
  },
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: '**', redirectTo: 'home' },
];
