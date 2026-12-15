import { HttpClient } from '@angular/common/http';
import { effect, inject, Injectable, signal } from '@angular/core';
import { catchError, of, switchMap, timer } from 'rxjs';
import { API_URL } from '../api-config';
import { Auth } from '../auth/auth';
import { AppNotification } from './report';

@Injectable({ providedIn: 'root' })
export class NotificationApi {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(Auth);
  readonly unreadCount = signal(0);
  private readonly refreshTick = signal(0);
  constructor() {
    effect(cleanup => {
      const userId = this.auth.currentUserId();
      this.refreshTick();
      this.unreadCount.set(0);
      if (!userId) return;
      const subscription = timer(0, 60000).pipe(
        switchMap(() => this.http.get<number>(`${API_URL}/notifications/unread-count`).pipe(catchError(() => of(0)))),
      ).subscribe(count => this.unreadCount.set(count));
      cleanup(() => subscription.unsubscribe());
    });
  }
  refresh(): void { this.refreshTick.update(value => value + 1); }
  mine() { return this.http.get<AppNotification[]>(`${API_URL}/notifications`); }
  markSeen(id: number) { return this.http.patch<void>(`${API_URL}/notifications/${id}/seen`, {}); }
}
