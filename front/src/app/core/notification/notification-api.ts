import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';

export interface Notification {
  id: number;
  content: string;
  seen: boolean;
  createdAt: string;
  targetPath: string | null;
}

@Injectable({ providedIn: 'root' })
export class NotificationApi {
  private readonly http = inject(HttpClient);

  getNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${API_URL}/notifications`);
  }

  getUnreadCount(): Observable<number> {
    return this.http.get<number>(`${API_URL}/notifications/unread-count`);
  }

  updateNotificationSeen(id: number, seen: boolean): Observable<Notification> {
    return this.http.put<Notification>(`${API_URL}/notifications/${id}`, { seen });
  }
}
