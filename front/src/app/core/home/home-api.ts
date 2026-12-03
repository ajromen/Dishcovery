import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { HomeStatsResponse } from './home-stats';
import { RecipeMapPoint } from './recipe-map-point';

@Injectable({ providedIn: 'root' })
export class HomeApi {
  private readonly http = inject(HttpClient);

  getStats(): Observable<HomeStatsResponse> {
    return this.http.get<HomeStatsResponse>(`${API_URL}/home/stats`);
  }

  getMapRecipes(): Observable<RecipeMapPoint[]> {
    return this.http.get<RecipeMapPoint[]>(`${API_URL}/home/map`);
  }
}
