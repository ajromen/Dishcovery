import { Component, effect, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Auth } from '../../core/auth/auth';
import { NotificationWebSocket } from '../../core/notification/notification-websocket';
import { Navbar } from '../navbar/navbar';
import { Footer } from '../footer/footer';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, Navbar, Footer],
  styles: ':host { display: flex; flex-direction: column; min-height: 100dvh; }',
  template: `
    <app-navbar />
    <main class="mx-auto w-full max-w-7xl flex-1 p-4 sm:px-6">
      <router-outlet />
    </main>
    <app-footer />

  `,
})
export class MainLayout {
  private readonly auth = inject(Auth);
  private readonly notificationWebSocket = inject(NotificationWebSocket);

  constructor() {
    effect(() => {
      if (this.auth.accessToken()) {
        this.notificationWebSocket.connect();
      } else {
        void this.notificationWebSocket.disconnect();
      }
    });
  }
}
