import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CategoryApi } from '../../core/category/category-api';
import { CategoryRequestType } from '../../core/category/category';

export interface CategoryRequestDialogData {
  requestType: CategoryRequestType;
  categoryLabel: string;
}

@Component({
  selector: 'app-category-request-dialog',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './category-request-dialog.html',
})
export class CategoryRequestDialog {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly api = inject(CategoryApi);
  private readonly dialogRef = inject<MatDialogRef<CategoryRequestDialog, boolean>>(MatDialogRef);

  protected readonly data = inject<CategoryRequestDialogData>(MAT_DIALOG_DATA);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly maxNameLength =
    this.data.requestType === 'MEASURING_UNIT' ? 50 : 200;

  protected readonly form = this.fb.group({
    proposedName: ['', [Validators.required, Validators.maxLength(200)]],
    explanation: ['', [Validators.maxLength(2000)]],
  });

  protected submit(): void {
    if (this.saving()) return;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Please fill in the required fields.');
      return;
    }

    const raw = this.form.getRawValue();
    const proposedName = raw.proposedName.trim();

    if (!proposedName) {
      this.error.set('Enter the name you would like to add.');
      return;
    }

    if (proposedName.length > this.maxNameLength) {
      this.error.set(
        `The name can have at most ${this.maxNameLength} characters for this category.`,
      );
      return;
    }

    this.saving.set(true);
    this.error.set(null);

    this.api
      .requestCategory({
        proposedName,
        explanation: raw.explanation.trim() || null,
        requestType: this.data.requestType,
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          this.error.set(this.messageFor(err));
        },
      });
  }

  protected cancel(): void {
    this.dialogRef.close(false);
  }

  private messageFor(error: HttpErrorResponse): string {
    if (error.status === 401) return 'Your session expired. Please sign in again.';

    const detail = error.error?.detail ?? error.error?.message;
    if (typeof detail === 'string' && detail.trim()) return detail;

    return 'Could not send the request. Please try again.';
  }
}
