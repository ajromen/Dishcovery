import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api-config';
import { ContentReport, ReportTarget } from './report';

@Injectable({ providedIn: 'root' })
export class ReportApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/reports`;
  create(reason: string, target: ReportTarget) {
    return this.http.post<ContentReport>(this.url, {
      reason, reportType: target.reportType, recipeId: target.recipeId ?? null,
      commentId: target.commentId ?? null, imageId: target.imageId ?? null,
    });
  }
  mine() { return this.http.get<ContentReport[]>(`${this.url}/mine`); }
  withdraw(id: number) { return this.http.patch<ContentReport>(`${this.url}/${id}/withdraw`, {}); }
  pending() { return this.http.get<ContentReport[]>(`${API_URL}/admin/reports`); }
  review(id: number, decision: 'ACCEPTED' | 'REJECTED') {
    return this.http.patch<ContentReport>(`${API_URL}/admin/reports/${id}/review`, { decision });
  }
}
export function reportError(error: HttpErrorResponse, fallback: string): string {
  if (error.status === 401) return 'Please sign in again.';
  if (error.status === 403) return 'You do not have permission for this action.';
  if (error.status === 404) return 'The reported content or report is no longer available.';
  if (error.status === 409) return 'This report has already been reviewed or withdrawn. Refresh the list.';
  return error.error?.detail || fallback;
}
