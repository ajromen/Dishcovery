import { TestBed } from '@angular/core/testing';
import { CanActivateFn } from '@angular/router';
import { signupStepGuard } from './signup-step-guard';

describe('signupStepGuard', () => {
  const executeGuard: CanActivateFn = (...guardParameters) =>
    TestBed.runInInjectionContext(() => signupStepGuard(...guardParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeGuard).toBeTruthy();
  });
});
