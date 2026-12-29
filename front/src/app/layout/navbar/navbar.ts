import { DatePipe } from '@angular/common';
import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { Auth } from '../../core/auth/auth';
import { NotificationApi, Notification } from '../../core/notification/notification-api';
import { NotificationWebSocket } from '../../core/notification/notification-websocket';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-navbar',
  imports: [
    RouterLink,
    RouterLinkActive,
    DatePipe,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
  ],
  templateUrl: './navbar.html',
})
export class Navbar implements OnInit, OnDestroy {
  protected auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly notificationApi = inject(NotificationApi);
  private readonly notificationWebSocket = inject(NotificationWebSocket);
  private notificationUpdatesSubscription?: Subscription;
  protected notifications = signal<Notification[]>([]);
  protected unreadCount = signal(0);

  ngOnInit(): void {
    this.notificationUpdatesSubscription = this.notificationWebSocket.updates$.subscribe((update) => {
      this.notifications.update((notifications) => [
        update.notification,
        ...notifications.filter((notification) => notification.id !== update.notification.id),
      ]);
      this.unreadCount.set(update.unreadCount);
    });

    if (this.auth.isLoggedIn()) {
      this.loadUnreadCount();
    }
  }

  ngOnDestroy(): void {
    this.notificationUpdatesSubscription?.unsubscribe();
  }

  protected loadUnreadCount(): void {
    this.notificationApi.getUnreadCount().subscribe({
      next: (count) => this.unreadCount.set(count),
      error: (error) => console.error('Could not load unread notification count', error),
    });
  }

  protected loadNotifications(): void {
    this.loadUnreadCount();
    this.notificationApi.getNotifications().subscribe({
      next: (notifications) => {
        this.notifications.set(notifications);
      },
      error: (error) => {
        console.error('Could not load notifications', error);
      },
    });
  }

  protected openNotification(notification: Notification): void {
    const targetPath = notification.targetPath;
    if (!targetPath) return;

    void this.router.navigateByUrl(targetPath);
    if (notification.seen) return;

    this.notificationApi.updateNotificationSeen(notification.id, true).subscribe({
      next: (updatedNotification) => {
        this.updateNotificationInList(updatedNotification);
      },
      error: (error) => {
        console.error('Could not mark notification as read', error);
      },
    });
  }

  protected toggleNotificationSeen(notification: Notification): void {
    const seen = !notification.seen;

    this.notificationApi.updateNotificationSeen(notification.id, seen).subscribe({
      next: (updatedNotification) => {
        this.updateNotificationInList(updatedNotification);
      },
      error: (error) => {
        console.error('Could not update notification status', error);
      },
    });
  }

  private updateNotificationInList(updatedNotification: Notification): void {
    const currentNotification = this.notifications().find((item) => item.id === updatedNotification.id);
    if (currentNotification && currentNotification.seen !== updatedNotification.seen) {
      this.unreadCount.update((count) => Math.max(0, count + (updatedNotification.seen ? -1 : 1)));
    }

    this.notifications.update((items) => items.map((item) =>
      item.id === updatedNotification.id ? updatedNotification : item,
    ));
  }

  protected searchRecipes(event: Event, value: string): void {
    event.preventDefault();
    void this.router.navigate(['/search'], { queryParams: { q: value.trim() || null } });
  }

  links = [
    { label: 'Home', path: '/home' },
    { label: 'Maps', path: '/home', fragment: 'map' },
    { label: 'My recipes', path: '/profile/recipes' },
  ];
}
