import { Routes } from '@angular/router';
import { ProfileLayout } from './profile-layout/profile-layout';

export const PROFILE_ROUTES: Routes = [
  {
    path: '',
    component: ProfileLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'info' },
      {
        path: 'info',
        title: 'Personal info',
        loadComponent: () => import('./pages/info/info').then((m) => m.Info),
      },
      {
        path: 'history',
        title: 'History',
        loadComponent: () => import('./pages/history/history').then((m) => m.History),
      },
      {
        path: 'recipes',
        title: 'My Recipes',
        loadComponent: () => import('./pages/recipes/recipes').then((m) => m.Recipes),
      },
      {
        path: 'liked-recipes',
        title: 'Liked Recipes',
        loadComponent: () =>
          import('./pages/liked-recipes/liked-recipes').then((m) => m.LikedRecipes),
      },
      {
        path: 'pantry',
        title: 'My Pantry',
        loadComponent: () => import('./pages/pantry/pantry').then((m) => m.Pantry),
      },
    ],
  },
];
