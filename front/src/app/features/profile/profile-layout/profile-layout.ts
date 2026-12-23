import { Component, computed, inject, input } from '@angular/core';
import { CanActivateFn, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatTabsModule } from '@angular/material/tabs';
import { A } from '@angular/cdk/keycodes';
import { Auth } from '../../../core/auth/auth';

@Component({
  selector: 'app-profile-layout',
  imports: [MatTabsModule, RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './profile-layout.html',
})
export class ProfileLayout {
  private auth = inject(Auth);
  id = input<string>();

  isOwn = computed(() => {
    const id = this.id();
    return !id || id === this.auth.currentUserId();
  });

  private allTabs = [
    { path: 'info', label: 'Personal info', public: true },
    { path: 'recipes', label: 'Recipes', public: true },
    { path: 'history', label: 'Recipe history', public: false },
    { path: 'liked-recipes', label: 'Liked recipes', public: false },
    { path: 'pantry', label: 'My pantry', public: false },
    { path: 'shopping-lists', label: 'Shopping lists', public: false },
    { path: 'reports', label: 'My reports', public: false },
  ];

  tabs = computed(() => this.allTabs.filter((t) => this.isOwn() || t.public));
}
