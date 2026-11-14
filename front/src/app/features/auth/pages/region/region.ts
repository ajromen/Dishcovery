import { Component, inject, signal, WritableSignal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { filter, switchMap, tap } from 'rxjs';
import { LocationApi } from '../../../../core/location/location-api';
import { Button } from '../../../../shared/ui/button/button';
import { FormField } from '../../../../shared/ui/form-field/form-field';
import { SelectInput } from '../../../../shared/ui/select-input/select-input';
import { StepIndicator } from '../../../../shared/ui/step-indicator/step-indicator';
import { SignupStore } from '../../signup-store';
import { Auth } from '../../../../core/auth/auth';
import { HttpErrorResponse } from '@angular/common/http';
import { RegisterRequest } from '../../../../core/auth/dto/register-request';

@Component({
  selector: 'app-region',
  imports: [ReactiveFormsModule, RouterLink, FormField, StepIndicator, SelectInput, Button],
  templateUrl: './region.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class Region {
  private fb = inject(NonNullableFormBuilder);
  private store = inject(SignupStore);
  private api = inject(LocationApi);

  private auth = inject(Auth);
  private router = inject(Router);

  loading = signal(false);
  errorMessage = signal('');

  form = this.fb.group({
    country: this.fb.control<string | null>(null, Validators.required),
    region: this.fb.control<string | null>({ value: null, disabled: true }),
    city: this.fb.control<string | null>({ value: null, disabled: true }),
  });

  countries = signal<string[]>([]);
  regions = signal<string[]>([]);
  cities = signal<string[]>([]);
  loadFailed = signal(false);

  constructor() {
    this.api
      .countries()
      .pipe(takeUntilDestroyed())
      .subscribe({
        next: (list) => this.countries.set(list),
        error: () => this.loadFailed.set(true),
      });

    this.form.controls.country.valueChanges
      .pipe(
        tap(() => this.clear(this.form.controls.region, this.regions)),
        filter((country): country is string => country !== null),
        switchMap((country) => this.api.regions(country)),
        takeUntilDestroyed(),
      )
      .subscribe((list) => {
        this.regions.set(list);
        if (list.length > 0) this.form.controls.region.enable();
      });

    this.form.controls.region.valueChanges
      .pipe(
        tap(() => this.clear(this.form.controls.city, this.cities)),
        filter((region): region is string => region !== null),
        switchMap((region) => this.api.cities(this.form.controls.country.value!, region)),
        takeUntilDestroyed(),
      )
      .subscribe((list) => {
        this.cities.set(list);
        if (list.length > 0) this.form.controls.city.enable();
      });
  }

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { country, region, city } = this.form.getRawValue();
    const payload: RegisterRequest = {
      ...this.store.credentials()!,
      country: country!,
      region,
      city,
    };

    this.loading.set(true);
    this.errorMessage.set('');

    this.auth.register(payload).subscribe({
      next: () => {
        this.store.reset(); // password no longer needed in memory
        this.router.navigate(['/auth/check-email']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.errorMessage.set(
          err.status === 409
            ? 'That email or username is already taken. Go back and change it.'
            : 'Something went wrong. Please try again.',
        );
      },
    });
  }

  private clear(control: FormControl<string | null>, options: WritableSignal<string[]>) {
    control.reset();
    control.disable();
    options.set([]);
  }
}
