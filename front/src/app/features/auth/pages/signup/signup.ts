import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { FormField } from '../../../../shared/ui/form-field/form-field';
import { PasswordInput } from '../../../../shared/ui/password-input/password-input';
import { StepIndicator } from '../../../../shared/ui/step-indicator/step-indicator';
import { SignupStore } from '../../signup-store';
import { TextInput } from '../../../../shared/ui/text-input/text-input';
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-signup',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    FormField,
    PasswordInput,
    StepIndicator,
    TextInput,
    MatButton,
  ],
  templateUrl: './signup.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class Signup {
  private fb = inject(NonNullableFormBuilder);
  private router = inject(Router);
  private store = inject(SignupStore);

  private saved = this.store.credentials();

  form = this.fb.group({
    username: [this.saved?.username ?? '', [Validators.required, Validators.minLength(3)]],
    email: [this.saved?.email ?? '', [Validators.required, Validators.email]],
    password: [this.saved?.password ?? '', [Validators.required, Validators.minLength(8)]],
  });

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.store.setCredentials(this.form.getRawValue());
    this.router.navigate(['/auth/signup/region']);
  }
}
