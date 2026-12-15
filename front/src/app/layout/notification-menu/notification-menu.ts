import { Component, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';
import { NotificationApi } from '../../core/report/notification-api';
import { AppNotification } from '../../core/report/report';

@Component({
  selector: 'app-notification-menu',
  imports: [DatePipe, MatButtonModule, MatIconModule, MatMenuModule],
  templateUrl: './notification-menu.html',
  styleUrl: './notification-menu.css',
})
export class NotificationMenu {
  protected readonly api = inject(NotificationApi);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly trigger = viewChild(MatMenuTrigger);
  private listRequest?: Subscription;
  protected readonly notifications = signal<AppNotification[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly opening = signal<number | null>(null);

  constructor() {
    this.destroyRef.onDestroy(() => this.listRequest?.unsubscribe());
  }

  protected load(event?: Event): void {
    event?.stopPropagation();
    this.listRequest?.unsubscribe();
    this.loading.set(true);
    this.error.set(null);
    this.notifications.set([]);
    this.listRequest = this.api.mine().subscribe({
      next: notices => {
        this.notifications.set(notices);
        this.loading.set(false);
        this.api.refresh();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Could not load notifications. Please try again.');
      },
    });
  }

  protected openNotification(event: Event, notice: AppNotification): void {
    event.stopPropagation();
    if (this.opening() !== null) return;
    if (notice.seen) { this.goToNotification(notice); return; }
    this.opening.set(notice.id);
    this.error.set(null);
    this.api.markSeen(notice.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.notifications.update(notices => notices.map(item => item.id === notice.id ? { ...item, seen: true } : item));
        this.opening.set(null);
        this.api.refresh();
        this.goToNotification(notice);
      },
      error: () => {
        this.opening.set(null);
        this.error.set('Could not mark the notification as read. Please try again.');
      },
    });
  }

  private goToNotification(notice: AppNotification): void {
    this.trigger()?.closeMenu();
    const path = notice.targetPath === '/profile/pantry' ? '/profile/pantry' : '/profile/reports';
    void this.router.navigate([path], { queryParams: { notification: notice.id } });
  }
}
