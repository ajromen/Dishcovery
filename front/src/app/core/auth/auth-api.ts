import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { AuthResponse } from './contracts/auth-response';
import { ForgotPasswordRequest } from './contracts/forgot-password-request';
import { LoginRequest } from './contracts/login-request';
import { RefreshRequest } from './contracts/refresh-request';
import { RegisterRequest } from './contracts/register-request';
import { ResetPasswordRequest } from './contracts/reset-password-request';

@Injectable({ providedIn: 'root' })
export class AuthApi {
  private readonly http = inject(HttpClient);

  register(data: RegisterRequest): Observable<void> {
    return this.http.post<void>(`${API_URL}/auth/register`, data);
  }

  verifyEmail(token: string): Observable<void> {
    return this.http.get<void>(`${API_URL}/auth/verify-email`, { params: { token } });
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/auth/login`, data);
  }

  refresh(data: RefreshRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/auth/refresh`, data);
  }

  logout(data: RefreshRequest): Observable<void> {
    return this.http.post<void>(`${API_URL}/auth/logout`, data);
  }

  forgotPassword(data: ForgotPasswordRequest): Observable<void> {
    return this.http.post<void>(`${API_URL}/auth/forgot-password`, data);
  }

  resetPassword(data: ResetPasswordRequest): Observable<void> {
    return this.http.post<void>(`${API_URL}/auth/reset-password`, data);
  }
}
