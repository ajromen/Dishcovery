import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, map, of } from 'rxjs';

const BASE = 'https://countriesnow.space/api/v0.1/countries';

interface ApiResponse<T> {
  error: boolean;
  msg: string;
  data: T;
}

@Injectable({ providedIn: 'root' })
export class LocationApi {
  private http = inject(HttpClient);

  countries() {
    return this.http
      .get<ApiResponse<{ name: string }[]>>(`${BASE}/iso`)
      .pipe(map((res) => res.data.map((c) => c.name).sort((a, b) => a.localeCompare(b))));
  }

  regions(country: string) {
    return this.http
      .post<ApiResponse<{ states: { name: string }[] }>>(`${BASE}/states`, { country })
      .pipe(
        map((res) => res.data.states.map((s) => s.name)),
        catchError(() => of([] as string[])), // "not found" just means no regions
      );
  }

  cities(country: string, region: string) {
    return this.http
      .post<ApiResponse<string[]>>(`${BASE}/state/cities`, { country, state: region })
      .pipe(
        map((res) => res.data),
        catchError(() => of([] as string[])),
      );
  }
}
