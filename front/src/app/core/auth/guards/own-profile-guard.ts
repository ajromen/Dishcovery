import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { Auth } from '../auth';

export const ownUserProfileGuard: CanActivateFn = (route) => {
  const auth = inject(Auth);
  const router = inject(Router);

  const userId = route.paramMap.get('id');
  const currentUserId = auth.currentUserId();

  if (userId && userId === currentUserId) {
    return router.createUrlTree(['/profile']);
  }

  return true;
};
