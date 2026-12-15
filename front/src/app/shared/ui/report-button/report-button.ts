import { Component, inject, input } from '@angular/core';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Auth } from '../../../core/auth/auth';
import { ReportTarget } from '../../../core/report/report';
import { ReportDialog } from './report-dialog';

@Component({
  selector: 'app-report-button',
  imports: [MatDialogModule],
  template: `
    @if (auth.isLoggedIn() && target()) {
      <button type="button" [attr.aria-label]="'Report ' + target()!.label" (click)="open()">
        <span aria-hidden="true">⚑</span> Report
      </button>
    }
  `,
  styles: `:host { display: inline-block; } button { display: inline-flex; align-items: center; gap: 4px; padding: 3px 0; border: 0; background: transparent; color: #6b7280; font: inherit; font-size: 12px; cursor: pointer; } button:hover { color: #b42318; text-decoration: underline; } button:focus-visible { outline: 2px solid #16a34a; outline-offset: 3px; }`,
})
export class ReportButton {
  readonly target = input<ReportTarget | null>(null);
  protected readonly auth = inject(Auth);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  protected open(): void {
    const target = this.target();
    if (!target) return;
    this.dialog.open<ReportDialog, ReportTarget, boolean>(ReportDialog, { width: '480px', maxWidth: '95vw', data: target })
      .afterClosed().subscribe(submitted => {
        if (submitted) this.snackbar.open('Report submitted. Track its status in Profile → My reports.', 'OK', { duration: 6000 });
      });
  }
}
