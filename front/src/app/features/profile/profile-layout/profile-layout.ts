import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatTabsModule } from '@angular/material/tabs';

@Component({
  selector: 'app-profile-layout',
  imports: [MatTabsModule, RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './profile-layout.html',
})
export class ProfileLayout {
  tabs = [
    { path: 'info', label: 'Personal info' },
    { path: 'settings', label: 'Settings' },
    { path: 'recipes', label: 'Recipes' },
    { path: 'liked-recipes', label: 'Liked recipes' },
    { path: 'pantry', label: 'My pantry' },
  ];
}
