import { Routes } from '@angular/router';
import { AuthLayout } from './auth-layout/auth-layout';
import { signupStepGuard } from './signup-step-guard';

export const AUTH_ROUTES: Routes = [
  {
    path: '',
    component: AuthLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'welcome' },
      {
        path: 'welcome',
        title: 'Welcome - Dishcovery',
        loadComponent: () => import('./pages/welcome/welcome').then((m) => m.Welcome),
      },
      { path: 'login', loadComponent: () => import('./pages/login/login').then((m) => m.Login) },
      {
        path: 'signup',
        loadComponent: () => import('./pages/signup/signup').then((m) => m.Signup),
      },
      {
        path: 'check-email',
        loadComponent: () => import('./pages/check-email/check-email').then((m) => m.CheckEmail),
      },
      {
        path: 'verify-email',
        loadComponent: () => import('./pages/verify-email/verify-email').then((m) => m.VerifyEmail),
      },
      {
        path: 'forgot-password',
        loadComponent: () =>
          import('./pages/forgot-password/forgot-password').then((m) => m.ForgotPassword),
      },
      {
        path: 'reset-password',
        loadComponent: () =>
          import('./pages/change-password/change-password').then((m) => m.ChangePassword ),
      },
      {
        path: 'signup/region',
        canActivate: [signupStepGuard],
        loadComponent: () => import('./pages/region/region').then((m) => m.Region),
      },
    ],
  },
];
