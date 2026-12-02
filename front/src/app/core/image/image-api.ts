import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { ImageResponse } from './image';

@Injectable({ providedIn: 'root' })
export class ImageApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_URL}/images`;

  url(id: string | null | undefined): string | null {
    return id ? `${this.baseUrl}/${id}` : null;
  }

  upload(file: File): Observable<ImageResponse> {
    const body = new FormData();
    body.append('file', file);
    return this.http.post<ImageResponse>(this.baseUrl, body);
  }
}
