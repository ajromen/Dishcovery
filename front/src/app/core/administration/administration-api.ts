import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api/api-config';

export interface AdminItem {
  id: number;
  name: string;
  timeRequired: boolean | undefined;
}

export interface AdminItemData {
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
  private http = inject(HttpClient);

  getItems(endpoint: string) {
    return this.http.get<AdminItem[]>(`${API_URL}/admin/${endpoint}`);
  }

  createItem(endpoint: string, item: AdminItemData) {
    return this.http.post<AdminItem>(`${API_URL}/admin/${endpoint}`, item);
  }

  updateItem(endpoint: string, id: number, item: AdminItemData) {
    return this.http.put<AdminItem>(`${API_URL}/admin/${endpoint}/${id}`, item);
  }

  deleteItem(endpoint: string, id: number) {
    return this.http.delete<void>(`${API_URL}/admin/${endpoint}/${id}`);
  }

  getAdditionRequests() {
    return this.http.get<AdditionRequest[]>(`${API_URL}/admin/addition-requests`);
  }

  approveAdditionRequest(id: number) {
    return this.http.post(`${API_URL}/admin/addition-requests/${id}/approve`, {});
  }

  rejectAdditionRequest(id: number) {
    return this.http.post(`${API_URL}/admin/addition-requests/${id}/reject`, {});
  }
}
