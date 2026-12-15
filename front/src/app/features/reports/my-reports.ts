import { Component, DestroyRef, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReportApi, reportError } from '../../core/report/report-api';
import { ContentReport, REPORT_STATUS_LABELS, REPORT_TYPE_LABELS } from '../../core/report/report';

@Component({
  selector: 'app-my-reports',
  imports: [DatePipe, RouterLink],
  templateUrl: './my-reports.html',
  styleUrl: './reports.css',
})
export class MyReports {
  private readonly api = inject(ReportApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private request?: Subscription;
  protected readonly reports = signal<ContentReport[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly withdrawing = signal<number | null>(null);
  protected readonly statuses = REPORT_STATUS_LABELS;
  protected readonly types = REPORT_TYPE_LABELS;
  constructor() {
    this.destroyRef.onDestroy(() => this.request?.unsubscribe());
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe(() => this.load());
  }

  protected load(): void {
    this.request?.unsubscribe();
    this.loading.set(true); this.error.set(null);
    this.request = this.api.mine().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: reports => { this.reports.set(reports); this.loading.set(false); },
      error: error => { this.error.set(reportError(error, 'Could not load your reports.')); this.loading.set(false); },
    });
  }
  protected withdraw(report: ContentReport): void {
    if (this.withdrawing() !== null) return;
    this.withdrawing.set(report.id); this.actionError.set(null);
    this.api.withdraw(report.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: updated => {
        this.reports.update(reports => reports.map(item => item.id === updated.id ? updated : item));
        this.withdrawing.set(null);
      },
      error: error => { this.withdrawing.set(null); this.actionError.set(reportError(error, 'Could not withdraw report.')); },
    });
  }
}
