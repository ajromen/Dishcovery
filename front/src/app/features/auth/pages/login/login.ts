import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../../../core/auth/auth';
import { FormField } from '../../../../shared/ui/form-field/form-field';
import { PasswordInput } from '../../../../shared/ui/password-input/password-input';
import { TextInput } from '../../../../shared/ui/text-input/text-input';
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-login',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    FormField,
    TextInput,
    PasswordInput,
    MatButton,
  ],
  templateUrl: './login.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class Login {
  private fb = inject(NonNullableFormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  form = this.fb.group({
    login: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
    password: ['', [Validators.required]],
  });

  loading = signal(false);
  errorMessage = signal('');

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/home']),
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.errorMessage.set(this.messageFor(err));
      },
    });
  }

  private messageFor(err: HttpErrorResponse) {
    if (err.status === 401) return 'Incorrect email or password.';
    if (err.status === 403) return 'Please verify your email first, then log in.';
    if (err.status === 0) return "Can't reach the server. Please try again.";
    return 'Something went wrong. Please try again.';
  }
}
