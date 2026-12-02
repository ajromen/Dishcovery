import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { AdditionRequest, AdminItem, AdminItemData } from './administration';

@Injectable({ providedIn: 'root' })
export class AdministrationApi {
  private readonly http = inject(HttpClient);

  getItems(endpoint: string): Observable<AdminItem[]> {
    return this.http.get<AdminItem[]>(`${API_URL}/admin/${endpoint}`);
  }

  createItem(endpoint: string, item: AdminItemData): Observable<AdminItem> {
    return this.http.post<AdminItem>(`${API_URL}/admin/${endpoint}`, item);
  }

  updateItem(endpoint: string, id: number, item: AdminItemData): Observable<AdminItem> {
    return this.http.put<AdminItem>(`${API_URL}/admin/${endpoint}/${id}`, item);
  }

  deleteItem(endpoint: string, id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/admin/${endpoint}/${id}`);
  }

  getAdditionRequests(): Observable<AdditionRequest[]> {
    return this.http.get<AdditionRequest[]>(`${API_URL}/admin/addition-requests`);
  }

  approveAdditionRequest(id: number): Observable<void> {
    return this.http.post<void>(`${API_URL}/admin/addition-requests/${id}/approve`, {});
  }

  rejectAdditionRequest(id: number): Observable<void> {
    return this.http.post<void>(`${API_URL}/admin/addition-requests/${id}/reject`, {});
  }
}
