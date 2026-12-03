import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { Auth } from '../../core/auth/auth';

export const ownProfileOnlyGuard: CanActivateFn = (route) => {
  const auth = inject(Auth);
  const router = inject(Router);
  const id = route.paramMap.get('id');
  return !id || id === auth.currentUserId() ? true : router.createUrlTree(['/users', id, 'info']);
};
