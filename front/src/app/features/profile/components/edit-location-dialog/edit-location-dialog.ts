import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal, WritableSignal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButton } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogActions,
  MatDialogClose,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { filter, of, switchMap, tap } from 'rxjs';
import { LocationApi } from '../../../../core/location/location-api';
import { User } from '../../../../core/models/user.model';
import { UserService } from '../../../../core/services/user.service';
import { SelectInput } from '../../../../shared/ui/select-input/select-input';

export interface EditLocationDialogData {
  userId: string;
  country: string | null;
  region: string | null;
  city: string | null;
}

@Component({
  selector: 'app-edit-location-dialog',
  imports: [
    ReactiveFormsModule,
    SelectInput,
    MatButton,
    MatDialogTitle,
    MatDialogContent,
    MatDialogActions,
    MatDialogClose,
  ],
  templateUrl: './edit-location-dialog.html',
})
export class EditLocationDialog {
  private fb = inject(NonNullableFormBuilder);
  private api = inject(LocationApi);
  private userService = inject(UserService);
  private dialogRef = inject<MatDialogRef<EditLocationDialog, User>>(MatDialogRef);
  private destroyRef = inject(DestroyRef);
  private data = inject<EditLocationDialogData>(MAT_DIALOG_DATA);

  saving = signal(false);
  errorMessage = signal('');
  loadFailed = signal(false);

  countries = signal<string[]>([]);
  regions = signal<string[]>([]);
  cities = signal<string[]>([]);

  form = this.fb.group({
    country: this.fb.control<string | null>(null, Validators.required),
    region: this.fb.control<string | null>({ value: null, disabled: true }),
    city: this.fb.control<string | null>({ value: null, disabled: true }),
  });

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
        tap(() => this.clear(this.form.controls.city, this.cities)),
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

    this.prefill();
  }

  // fill the form with the user's current location without triggering the cascade
  private prefill() {
    const { country, region, city } = this.data;
    if (!country) return;

    this.form.controls.country.setValue(country, { emitEvent: false });

    this.api
      .regions(country)
      .pipe(
        tap((list) => {
          this.regions.set(list);
          if (list.length > 0) this.form.controls.region.enable({ emitEvent: false });
        }),
        switchMap(() => {
          if (!region) return of<string[]>([]);
          this.form.controls.region.setValue(region, { emitEvent: false });
          return this.api.cities(country, region);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((list) => {
        this.cities.set(list);
        if (list.length > 0) {
          this.form.controls.city.enable({ emitEvent: false });
          this.form.controls.city.setValue(city, { emitEvent: false });
        }
      });
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { country, region, city } = this.form.getRawValue();
    this.saving.set(true);
    this.errorMessage.set('');

    this.userService
      .updateLocation(this.data.userId, { country: country!, region, city })
      .subscribe({
        next: (updated) => this.dialogRef.close(updated),
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          this.errorMessage.set(
            err.status === 403
              ? 'You are not allowed to change this location.'
              : 'Could not save location. Please try again.',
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
