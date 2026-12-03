import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { LocationApiResponse } from './location';

const BASE = 'https://countriesnow.space/api/v0.1/countries';

@Injectable({ providedIn: 'root' })
export class LocationApi {
  private readonly http = inject(HttpClient);

  countries(): Observable<string[]> {
    return this.http
      .get<LocationApiResponse<{ name: string }[]>>(`${BASE}/iso`)
      .pipe(map((res) => res.data.map((c) => c.name).sort((a, b) => a.localeCompare(b))));
  }

  regions(country: string): Observable<string[]> {
    return this.http
      .post<LocationApiResponse<{ states: { name: string }[] }>>(`${BASE}/states`, { country })
      .pipe(
        map((res) => res.data.states.map((s) => s.name)),
        catchError(() => of([])),
      );
  }

  cities(country: string, region: string): Observable<string[]> {
    return this.http
      .post<LocationApiResponse<string[]>>(`${BASE}/state/cities`, { country, state: region })
      .pipe(
        map((res) => res.data),
        catchError(() => of([])),
      );
  }
}
