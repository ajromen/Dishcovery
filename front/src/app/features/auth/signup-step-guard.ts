import { CanActivateFn } from '@angular/router';

export const signupStepGuard: CanActivateFn = (route, state) => {
  return true;
};
