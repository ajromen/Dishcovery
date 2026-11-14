import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Auth } from '../../../../core/auth/auth';
import { Button } from '../../../../shared/ui/button/button';

@Component({
  selector: 'app-verify-email',
  imports: [RouterLink, Button],
  templateUrl: './verify-email.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class VerifyEmail {
  private auth = inject(Auth);
  private token = inject(ActivatedRoute).snapshot.queryParamMap.get('token');

  status = signal<'loading' | 'success' | 'error'>('loading');

  constructor() {
    if (!this.token) {
      this.status.set('error');
      return;
    }

    this.auth.verifyEmail(this.token).subscribe({
      next: () => this.status.set('success'),
      error: () => this.status.set('error'),
    });
  }
}
