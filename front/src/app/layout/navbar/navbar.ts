import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { Auth } from '../../core/auth/auth';
import { NotificationApi, Notification } from '../../core/notification/notification-api';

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
export class Navbar {
  protected auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly notificationApi = inject(NotificationApi);
  protected notifications = signal<Notification[]>([]);

  protected loadNotifications(): void {
    this.notificationApi.getNotifications().subscribe({
      next: (notifications) => {
        this.notifications.set(notifications);
      },
      error: (error) => {
        console.error('Could not load notifications', error);
      },
    });
  }

  protected toggleNotificationSeen(notification: Notification): void {
    const seen = !notification.seen;

    this.notificationApi.updateNotificationSeen(notification.id, seen).subscribe({
      next: (updatedNotification) => {
        this.notifications.update((items) => items.map((item) =>
          item.id === updatedNotification.id ? updatedNotification : item,
        ));
      },
      error: (error) => {
        console.error('Could not update notification status', error);
      },
    });
  }

  protected searchRecipes(event: Event, value: string): void {
    event.preventDefault();
    void this.router.navigate(['/search'], { queryParams: { q: value.trim() || null } });
  }

  links = [
    { label: 'Home', path: '/home' },
    { label: 'Maps', path: '/profile/settings' },
    { label: 'My recipes', path: '/profile/recipes' },
  ];
}
