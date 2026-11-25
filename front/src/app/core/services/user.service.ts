import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api/api-config';
import { UpdateLocationRequest, UpdateUserRequest, User } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private baseUrl = `${API_URL}/users`;

  getById(id: string): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/${id}`);
  }

  update(id: string, body: UpdateUserRequest): Observable<User> {
    return this.http.put<User>(`${this.baseUrl}/${id}`, body);
  }

  updateLocation(id: string, body: UpdateLocationRequest): Observable<User> {
    return this.http.put<User>(`${this.baseUrl}/${id}/location`, body);
  }

  setProfilePicture(id: string, file: File): Observable<User> {
    const body = new FormData();
    body.append('file', file);

    return this.http.put<User>(`${this.baseUrl}/${id}/profile-picture`, body);
  }

  deleteProfilePicture(id: string): Observable<User> {
    return this.http.delete<User>(`${this.baseUrl}/${id}/profile-picture`);
  }
}
