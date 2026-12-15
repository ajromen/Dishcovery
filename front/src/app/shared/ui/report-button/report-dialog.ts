import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReportApi, reportError } from '../../../core/report/report-api';
import { ReportTarget } from '../../../core/report/report';

@Component({
  selector: 'app-report-dialog',
  imports: [ReactiveFormsModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>Report {{ target.label }}</h2>
    <form (submit)="$event.preventDefault(); submit()">
      <mat-dialog-content>
        <p class="intro">Tell us why this content is inappropriate. An administrator will review your report.</p>
        <label for="report-reason">Reason for reporting</label>
        <textarea id="report-reason" rows="5" maxlength="2000" [formControl]="reason" [readOnly]="saving()" placeholder="Describe the issue..."></textarea>
        <p class="counter">{{ reason.value.length }}/2000</p>
        @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button type="button" class="secondary" [disabled]="saving()" (click)="close()">Cancel</button>
        <button type="submit" class="primary" [disabled]="saving()">{{ saving() ? 'Sending...' : 'Submit report' }}</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .intro { color: #6b7280; font-size: 13px; margin: 0 0 16px; line-height: 1.6; }
    label { display: block; color: #004e1d; font-weight: 600; font-size: 13px; margin-bottom: 6px; }
    textarea { display: block; width: 100%; box-sizing: border-box; border: 1px solid #d5dfd8; border-radius: 8px; padding: 10px; resize: vertical; font: inherit; color: #252525; }
    .counter { margin: 4px 0; text-align: right; color: #6b7280; font-size: 11px; }
    .error { color: #b42318; font-size: 13px; }
    button { padding: 9px 16px; border-radius: 8px; cursor: pointer; font-size: 13px; }
    .primary { background: #16a34a; color: #fff; border: 1px solid #16a34a; }
    .secondary { background: #fff; color: #004e1d; border: 1px solid #d5dfd8; }
    button:disabled { opacity: .5; cursor: default; }
  `,
})
export class ReportDialog {
  protected readonly target = inject<ReportTarget>(MAT_DIALOG_DATA);
  private readonly dialog = inject<MatDialogRef<ReportDialog, boolean>>(MatDialogRef);
  private readonly api = inject(ReportApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly reason = new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(2000)] });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected close(): void { if (!this.saving()) this.dialog.close(false); }
  protected submit(): void {
    if (this.saving()) return;
    if (this.reason.invalid || !this.reason.value.trim()) { this.error.set('Enter a reason of up to 2000 characters.'); return; }
    this.saving.set(true);
    this.dialog.disableClose = true;
    this.error.set(null);
    this.api.create(this.reason.value.trim(), this.target).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => this.dialog.close(true),
      error: error => {
        this.saving.set(false); this.dialog.disableClose = false;
        this.error.set(reportError(error, 'Could not submit the report. Please try again.'));
      },
    });
  }
}
