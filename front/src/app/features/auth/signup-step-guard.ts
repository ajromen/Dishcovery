import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SignupStore } from './signup-store';

export const signupStepGuard: CanActivateFn = () => {
  const hasStepOne = inject(SignupStore).credentials() !== null;
  return hasStepOne ? true : inject(Router).createUrlTree(['/auth/signup']);
};
