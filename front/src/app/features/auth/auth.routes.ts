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
      {
        path: 'login',
        title: 'Login - Dishcovery',
        loadComponent: () => import('./pages/login/login').then((m) => m.Login),
      },
      {
        path: 'signup',
        title: 'Signup - Dishcovery',

        loadComponent: () => import('./pages/signup/signup').then((m) => m.Signup),
      },
      {
        path: 'check-email',
        title: 'Check email - Dishcovery',

        loadComponent: () => import('./pages/check-email/check-email').then((m) => m.CheckEmail),
      },
      {
        path: 'verify-email',
        title: 'Verify email - Dishcovery',

        loadComponent: () => import('./pages/verify-email/verify-email').then((m) => m.VerifyEmail),
      },
      {
        path: 'forgot-password',
        title: 'Forgot password - Dishcovery',

        loadComponent: () =>
          import('./pages/forgot-password/forgot-password').then((m) => m.ForgotPassword),
      },
      {
        path: 'reset-password',
        title: 'Reset password - Dishcovery',

        loadComponent: () =>
          import('./pages/change-password/change-password').then((m) => m.ChangePassword),
      },
      {
        path: 'signup/region',
        title: 'Signup - Dishcovery',

        canActivate: [signupStepGuard],
        loadComponent: () => import('./pages/region/region').then((m) => m.Region),
      },
    ],
  },
];
