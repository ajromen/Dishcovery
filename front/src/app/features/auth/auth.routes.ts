import { Routes } from '@angular/router';
import { AuthLayout } from './auth-layout/auth-layout';
import { signupStepGuard } from './signup-step-guard';

export const AUTH_ROUTES: Routes = [
    {
        path: '',
        component: AuthLayout,
        children: [
            { path: '', pathMatch: 'full', redirectTo: 'welcome' },
            { path: 'welcome', title: 'Welcome - Dishcovery', loadComponent: () => import('./pages/welcome/welcome').then(m => m.Welcome) },
            { path: 'login', loadComponent: () => import('./pages/login/login').then(m => m.Login) },
            { path: 'signup', loadComponent: () => import('./pages/signup/signup').then(m => m.Signup) },
            {
                path: 'signup/region',
                canActivate: [signupStepGuard],
                loadComponent: () => import('./pages/region/region').then(m => m.Region),
            },
        ],
    },
];