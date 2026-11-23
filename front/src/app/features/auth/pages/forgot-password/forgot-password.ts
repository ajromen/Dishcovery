import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../../../../core/auth/auth';
import { Button } from '../../../../shared/ui/button/button';
import { FormField } from '../../../../shared/ui/form-field/form-field';
import { TextInput } from '../../../../shared/ui/text-input/text-input';
import { ForgotPasswordRequest } from '../../../../core/auth/dto/forgot-password-request';

@Component({
  selector: 'app-forgot-password',
  imports: [ReactiveFormsModule, RouterLink, FormField, TextInput, Button],
  templateUrl: './forgot-password.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class ForgotPassword {
  private fb = inject(NonNullableFormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  loading = signal(false);
  errorMessage = signal('');

  form = this.fb.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
  });

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    const { email } = this.form.getRawValue();

    this.auth.forgotPassword({email: email}).subscribe({
      next: () => {
        this.router.navigate(['/auth/check-email']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.errorMessage.set(
          err.status === 0
            ? "Can't reach the server. Please try again."
            : 'Something went wrong. Please try again.',
        );
      },
    });
  }
}
