import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth/guard';
import { Navbar } from './shared/ui/navbar/navbar';
export const routes: Routes = [
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },
  {
    path: 'home',
     // shouldn't be guarded remove when home is not test only
    loadComponent: () => import('./features/home/home').then((m) => m.Home),
  },
  {
    path: 'recipe/:id',
    loadComponent: () => import('./features/recipe-details/recipe-details').then((m) => m.RecipeDetails),
  },
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: '**', redirectTo: 'home' },
  
];
