import { Injectable, inject } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import { Subject } from 'rxjs';
import { Auth } from '../auth/auth';
import { Notification } from './notification-api';

export interface NotificationUpdate {
  notification: Notification;
  unreadCount: number;
}

@Injectable({ providedIn: 'root' })
export class NotificationWebSocket {
  private readonly auth = inject(Auth);
  private readonly updatesSubject = new Subject<NotificationUpdate>();
  private client: Client | null = null;

  readonly updates$ = this.updatesSubject.asObservable();

  connect(): void {
    const token = this.auth.accessToken();
    if (!token || this.client?.active) return;

    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws';
    const client = new Client({
      brokerURL: `${protocol}://${window.location.host}/ws`,
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe('/user/queue/notifications', (message: IMessage) => {
          this.handleMessage(message);
        });
      },
    });

    this.client = client;
    void client.activate();
  }

  async disconnect(): Promise<void> {
    const client = this.client;
    this.client = null;
    if (client) await client.deactivate();
  }

  private handleMessage(message: IMessage): void {
    try {
      this.updatesSubject.next(JSON.parse(message.body) as NotificationUpdate);
    } catch (error) {
      console.error('Could not read notification update', error);
    }
  }
}
