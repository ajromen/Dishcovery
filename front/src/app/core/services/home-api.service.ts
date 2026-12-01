import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api/api-config';
import { RecipeMapPoint } from '../models/recipe-map.model';
import { HomeStatsResponse } from '../models/home-stats.model';

@Injectable({
  providedIn: 'root',
})
export class HomeApi {
  private readonly http = inject(HttpClient);

  getStats(): Observable<HomeStatsResponse> {
    return this.http.get<HomeStatsResponse>(
      `${API_URL}/home/stats`
    );
  }
  getMapRecipes(): Observable<RecipeMapPoint[]> {
    return this.http.get<RecipeMapPoint[]>(`${API_URL}/home/map`);
  }
}