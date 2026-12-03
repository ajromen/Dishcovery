import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../auth';

export const adminGuard: CanActivateFn = () =>
  inject(Auth).isAdmin() ? true : inject(Router).createUrlTree(['/home']);
