import { Component, computed, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-info',
  imports: [MatButtonModule, MatIconModule],
  styleUrl: './info.css',
  templateUrl: './info.html',
})
export class Info {
  name = signal('Pera Peric');
  email = signal('user@example.com');
  phone = signal('+381 63 000 000');

  avatarUrl = signal<string | null>(null);

  initials = computed(() =>
    this.name()
      .split(' ')
      .map((p) => p[0])
      .join('')
      .slice(0, 2)
      .toUpperCase(),
  );

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = () => this.avatarUrl.set(reader.result as string);
    reader.readAsDataURL(file);

    input.value = '';
  }

  deleteAvatar() {
    this.avatarUrl.set(null);
  }
}
