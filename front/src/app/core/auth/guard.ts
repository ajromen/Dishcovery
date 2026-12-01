import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from './auth';

export const authGuard: CanActivateFn = () =>
  inject(Auth).isLoggedIn() ? true : inject(Router).createUrlTree(['/auth/welcome']);

export const guestGuard: CanActivateFn = () =>
  inject(Auth).isLoggedIn() ? inject(Router).createUrlTree(['/home']) : true;

export const adminGuard: CanActivateFn = () =>
  inject(Auth).isAdmin() ? true : inject(Router).createUrlTree(['/home']);