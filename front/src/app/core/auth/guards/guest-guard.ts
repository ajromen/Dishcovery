import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../auth';

export const guestGuard: CanActivateFn = () =>
  inject(Auth).isLoggedIn() ? inject(Router).createUrlTree(['/home']) : true;
