import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { Auth } from '../../../../core/auth/auth';
import { Button } from '../../../../shared/ui/button/button';
import { FormField } from '../../../../shared/ui/form-field/form-field';
import { PasswordInput } from '../../../../shared/ui/password-input/password-input';
import { ResetPasswordRequest } from '../../../../core/auth/dto/reset-password-request';

function passwordsMatch(control: AbstractControl): ValidationErrors | null {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  if (!password || !confirmPassword) return null;

  return password === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  selector: 'app-change-password',
  imports: [ReactiveFormsModule, RouterLink, FormField, PasswordInput, Button],
  templateUrl: './change-password.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class ChangePassword {
  private fb = inject(NonNullableFormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  private token = this.route.snapshot.queryParamMap.get('token');

  loading = signal(false);
  errorMessage = signal('');
  success = signal(false);

  form = this.fb.group(
    {
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatch },
  );

  submit() {
    if (!this.token) {
      this.errorMessage.set('Invalid or missing password reset link.');
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    const { password } = this.form.getRawValue();
    const data: ResetPasswordRequest = {token: this.token, newPassword: password};
    this.auth.resetPassword(data).subscribe({
      next: () => {
        this.loading.set(false);
        this.success.set(true);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);

        this.errorMessage.set(
          err.status === 400
            ? 'This reset link is invalid or has expired. Request a new one.'
            : err.status === 0
              ? "Can't reach the server. Please try again."
              : 'Something went wrong. Please try again.',
        );
      },
    });
  }
}
