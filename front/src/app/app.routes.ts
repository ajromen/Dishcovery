import { Routes } from '@angular/router';
import { adminGuard } from './core/auth/guards/admin-guard';
import { authGuard } from './core/auth/guards/auth-guard';
import { guestGuard } from './core/auth/guards/guest-guard';
import { ownUserProfileGuard } from './core/auth/guards/own-profile-guard';


export const routes: Routes = [
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },

  {
    path: '',
    loadComponent: () => import('./layout/main-layout/main-layout').then((m) => m.MainLayout),
    children: [
      {
        path: 'admin/reports',
        canActivate: [adminGuard],
        loadComponent: () => import('./features/reports/admin-reports').then(m => m.AdminReports),
      },
      {
        path: 'admin/:category',

        canActivate: [adminGuard],
        loadComponent: () => import('./features/administration/category-editor/category-editor').then((m) => m.CategoryEditor),
      },
      {
        path: 'admin',
        canActivate: [adminGuard],
        loadComponent: () => import('./features/administration/administration').then((m) => m.Administration),

      },
      {
        path: 'profile',
        canActivate: [authGuard],
        loadChildren: () =>
          import('./features/profile/profile.routes').then((m) => m.PROFILE_ROUTES),
      },
      {
        path: 'users/:id',
        canActivate: [ownUserProfileGuard],
        loadChildren: () =>
          import('./features/profile/profile.routes').then((m) => m.PROFILE_ROUTES),
      },
      {
        path: 'search',
        title: 'Search recipes',
        canActivate: [authGuard],
        loadComponent: () => import('./features/recipe-search/recipe-search').then((m) => m.RecipeSearch),
      },
      {
        path: 'home',
        loadComponent: () => import('./features/home/home').then((m) => m.Home),
      },
      { path: '', pathMatch: 'full', redirectTo: '/home' },

      {
        path: 'recipe/new',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/recipe-editor/recipe-editor').then((m) => m.RecipeEditor),
      },
      {
        path: 'recipe/:id/edit',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/recipe-editor/recipe-editor').then((m) => m.RecipeEditor),
      },
      {
        path: 'recipe/:id',
        loadComponent: () =>
          import('./features/recipe-details/recipe-details').then((m) => m.RecipeDetails),
      },
      {
        path: '**',
        loadComponent: () => import('./features/not-found/not-found').then((m) => m.NotFound),
      },
    ],
  },
];
