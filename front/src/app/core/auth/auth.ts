import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize, Observable, shareReplay, tap, throwError } from 'rxjs';
import { AuthApi } from './auth-api';
import { AuthResponse } from './contracts/auth-response';
import { ForgotPasswordRequest } from './contracts/forgot-password-request';
import { LoginRequest } from './contracts/login-request';
import { RegisterRequest } from './contracts/register-request';
import { ResetPasswordRequest } from './contracts/reset-password-request';

const ACCESS_KEY = 'dishcovery.accessToken';
const REFRESH_KEY = 'dishcovery.refreshToken';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly api = inject(AuthApi);
  private readonly router = inject(Router);

  readonly accessToken = signal<string | null>(localStorage.getItem(ACCESS_KEY));
  readonly refreshToken = signal<string | null>(localStorage.getItem(REFRESH_KEY));
  readonly isLoggedIn = computed(() => this.accessToken() !== null);

  readonly currentUserId = computed<string | null>(() => {
    const token = this.accessToken();
    if (!token) return null;
    try {
      const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(payload)).sub ?? null;
    } catch {
      return null;
    }
  });

  readonly isAdmin = computed<boolean>(() => {
  const token = this.accessToken();

  if (!token) return false;

  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).role === 'ADMIN';
  } catch {
    return false;
  }
});

  private refreshing$: Observable<AuthResponse> | null = null;

  register(data: RegisterRequest) {
    return this.api.register(data);
  }

  verifyEmail(token: string) {
    return this.api.verifyEmail(token);
  }

  login(data: LoginRequest) {
    return this.api.login(data).pipe(tap((tokens) => this.saveTokens(tokens)));
  }

  refresh(): Observable<AuthResponse> {
    const refreshToken = this.refreshToken();
    if (!refreshToken) return throwError(() => new Error('No refresh token'));

    if (!this.refreshing$) {
      this.refreshing$ = this.api.refresh({ refreshToken }).pipe(
        tap((tokens) => this.saveTokens(tokens)),
        finalize(() => (this.refreshing$ = null)),
        shareReplay(1),
      );
    }
    return this.refreshing$;
  }

  logout() {
    const refreshToken = this.refreshToken();
    this.clearSession();

    if (refreshToken) {
      this.api.logout({ refreshToken }).subscribe({ error: () => {} });
    }
    this.router.navigate(['/auth/login']);
  }

  forgotPassword(data: ForgotPasswordRequest) {
    return this.api.forgotPassword(data);
  }

  resetPassword(data: ResetPasswordRequest) {
    return this.api.resetPassword(data);
  }

  private saveTokens(tokens: AuthResponse) {
    localStorage.setItem(ACCESS_KEY, tokens.accessToken);
    localStorage.setItem(REFRESH_KEY, tokens.refreshToken);
    this.accessToken.set(tokens.accessToken);
    this.refreshToken.set(tokens.refreshToken);
  }

  private clearSession() {
    localStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
    this.accessToken.set(null);
    this.refreshToken.set(null);
  }
}
