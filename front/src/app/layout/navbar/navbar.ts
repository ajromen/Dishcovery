import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { Auth } from '../../core/auth/auth';
import { NotificationMenu } from '../notification-menu/notification-menu';

@Component({
  selector: 'app-navbar',
  imports: [
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    NotificationMenu,
  ],
  templateUrl: './navbar.html',
})
export class Navbar {
  protected auth = inject(Auth);
  private readonly router = inject(Router);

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
