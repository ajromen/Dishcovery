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
        title: 'Welcome',
        loadComponent: () => import('./welcome/welcome').then((m) => m.Welcome),
      },
      {
        path: 'login',
        title: 'Login',
        loadComponent: () => import('./login/login').then((m) => m.Login),
      },
      {
        path: 'signup',
        title: 'Signup',

        loadComponent: () => import('./signup/signup').then((m) => m.Signup),
      },
      {
        path: 'check-email',
        title: 'Check email',

        loadComponent: () => import('./check-email/check-email').then((m) => m.CheckEmail),
      },
      {
        path: 'verify-email',
        title: 'Verify email',

        loadComponent: () => import('./verify-email/verify-email').then((m) => m.VerifyEmail),
      },
      {
        path: 'forgot-password',
        title: 'Forgot password',

        loadComponent: () =>
          import('./forgot-password/forgot-password').then((m) => m.ForgotPassword),
      },
      {
        path: 'reset-password',
        title: 'Reset password',

        loadComponent: () =>
          import('./change-password/change-password').then((m) => m.ChangePassword),
      },
      {
        path: 'signup/region',
        title: 'Signup - Select region',

        canActivate: [signupStepGuard],
        loadComponent: () => import('./region/region').then((m) => m.Region),
      },
    ],
  },
];
