import { Component, DestroyRef, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReportApi, reportError } from '../../core/report/report-api';
import { ContentReport, REPORT_TYPE_LABELS } from '../../core/report/report';
import { NotificationApi } from '../../core/report/notification-api';

@Component({
  selector: 'app-admin-reports',
  imports: [DatePipe, RouterLink],
  templateUrl: './admin-reports.html',
  styleUrl: './reports.css',
})
export class AdminReports {
  private readonly api = inject(ReportApi);
  private readonly notificationApi = inject(NotificationApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly reports = signal<ContentReport[]>([]);
  protected readonly loading = signal(false);
  protected readonly pending = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly message = signal<string | null>(null);
  protected readonly types = REPORT_TYPE_LABELS;
  constructor() { this.load(); }
  protected load(): void {
    this.loading.set(true); this.error.set(null);
    this.api.pending().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: reports => { this.reports.set(reports); this.loading.set(false); },
      error: error => { this.error.set(reportError(error, 'Could not load reports.')); this.loading.set(false); },
    });
  }
  protected review(report: ContentReport, decision: 'ACCEPTED' | 'REJECTED'): void {
    if (this.pending() !== null) return;
    this.pending.set(report.id); this.actionError.set(null); this.message.set(null);
    this.api.review(report.id, decision).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.reports.update(reports => reports.filter(item => item.id !== report.id));
        this.pending.set(null); this.notificationApi.refresh();
        this.message.set(`Report #${report.id} ${decision === 'ACCEPTED' ? 'accepted' : 'rejected'}. The reporter has been notified.`);
      },
      error: error => { this.pending.set(null); this.actionError.set(reportError(error, 'Could not review report.')); },
    });
  }
}
