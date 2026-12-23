import { Routes } from '@angular/router';
import { ProfileLayout } from './profile-layout/profile-layout';
import { ownProfileOnlyGuard } from './own-profile-only-guard';

export const PROFILE_ROUTES: Routes = [
  {
    path: '',
    component: ProfileLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'info' },

      {
        path: 'info',
        title: 'Personal info',
        loadComponent: () => import('./info/info').then((m) => m.Info),
      },
      {
        path: 'recipes',
        title: 'Recipes',
        loadComponent: () => import('./recipes/recipes').then((m) => m.Recipes),
      },

      {
        path: '',
        canActivate: [ownProfileOnlyGuard],
        children: [
          {
            path: 'reports',
            title: 'My reports',
            loadComponent: () => import('../reports/my-reports').then(m => m.MyReports),
          },
          {
            path: 'history',
            title: 'History',
            loadComponent: () => import('./history/history').then((m) => m.History),
          },
          {
            path: 'liked-recipes',
            title: 'Liked Recipes',
            loadComponent: () =>
              import('./liked-recipes/liked-recipes').then((m) => m.LikedRecipes),
          },
          {
            path: 'shopping-lists',
            title: 'Shopping lists',
            loadComponent: () => import('./shopping-lists/shopping-lists').then(m => m.ShoppingLists),
          },
          {
            path: 'shopping-lists/:listId',
            title: 'Shopping list',
            loadComponent: () => import('./shopping-lists/shopping-list-details').then(m => m.ShoppingListDetails),
          },
          {
            path: 'pantry',
            title: 'My Pantry',
            loadComponent: () => import('./pantry/pantry').then((m) => m.Pantry),
          },
        ],
      },
    ],
  },
];
