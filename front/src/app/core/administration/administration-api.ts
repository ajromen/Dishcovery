import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';

export interface AdminItemResponse {
  id: number;
  name: string;
  timeRequired: boolean | undefined;
}

export interface AdminItemRequest {
  name: string;
  timeRequired: boolean | undefined;
}


export interface AdditionRequest {
  id: number;
  proposedName: string;
  explanation: string;
  requestType: string;
}


@Injectable({ providedIn: 'root' })
export class AdministrationApi {
  private readonly http = inject(HttpClient);

  getItems(endpoint: string): Observable<AdminItemResponse[]> {
    return this.http.get<AdminItemResponse[]>(`${API_URL}/admin/${endpoint}`);
  }

  createItem(endpoint: string, item: AdminItemRequest): Observable<AdminItemResponse> {
    return this.http.post<AdminItemResponse>(`${API_URL}/admin/${endpoint}`, item);
  }

  updateItem(endpoint: string, id: number, item: AdminItemRequest): Observable<AdminItemResponse> {
    return this.http.put<AdminItemResponse>(`${API_URL}/admin/${endpoint}/${id}`, item);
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
