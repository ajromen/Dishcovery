import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize, Observable, shareReplay, tap, throwError } from 'rxjs';
import { API_URL } from '../api/api-config';
import { AuthResponse } from './dto/auth-response';
import { LoginRequest } from './dto/login-request';
import { RegisterRequest } from './dto/register-request';
import { ForgotPasswordRequest } from './dto/forgot-password-request';
import { ResetPasswordRequest } from './dto/reset-password-request';

const ACCESS_KEY = 'dishcovery.accessToken';
const REFRESH_KEY = 'dishcovery.refreshToken';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);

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
    return this.http.post<void>(`${API_URL}/auth/register`, data);
  }

  verifyEmail(token: string) {
    return this.http.get<void>(`${API_URL}/auth/verify-email`, { params: { token } });
  }

  login(data: LoginRequest) {
    return this.http
      .post<AuthResponse>(`${API_URL}/auth/login`, data)
      .pipe(tap((tokens) => this.saveTokens(tokens)));
  }

  refresh(): Observable<AuthResponse> {
    const refreshToken = this.refreshToken();
    if (!refreshToken) return throwError(() => new Error('No refresh token'));

    if (!this.refreshing$) {
      this.refreshing$ = this.http
        .post<AuthResponse>(`${API_URL}/auth/refresh`, { refreshToken })
        .pipe(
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
      this.http.post(`${API_URL}/auth/logout`, { refreshToken }).subscribe({ error: () => {} });
    }
    this.router.navigate(['/auth/login']);
  }

  forgotPassword(data: ForgotPasswordRequest) {
    return this.http.post<void>(`${API_URL}/auth/forgot-password`, data);
  }

  resetPassword(data: ResetPasswordRequest) {
    return this.http.post<void>(`${API_URL}/auth/reset-password`, data);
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
