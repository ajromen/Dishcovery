import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { Auth } from '../../core/auth/auth';

@Component({
  selector: 'app-navbar',
  imports: [
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
  ],
  templateUrl: './navbar.html',
})
export class Navbar {
  protected auth = inject(Auth);
  links = [
    { label: 'Home', path: '/home' },
    { label: 'Maps', path: '/profile/settings' },
    { label: 'My recipes', path: '/profile/recipes' },
    { label: 'Pantry', path: '/profile/pantry' },
  ];
}
