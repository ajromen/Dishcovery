import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { RecipeSearchRequest, SearchFilterOptions } from './recipe-search';
import { RecipeDetailsData, RecipePage, RecipeUpsertData } from './recipe';

@Injectable({ providedIn: 'root' })
export class RecipeApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_URL}/recipes`;

  search(filters: RecipeSearchRequest): Observable<RecipePage> {
    return this.http.post<RecipePage>(`${this.baseUrl}/search`, filters);
  }

  getSearchFilters(): Observable<SearchFilterOptions> {
    return this.http.get<SearchFilterOptions>(`${API_URL}/recipe-filters`);
  }

  getNewest(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/newest`, { params: { page, size } });
  }

  getMostPopular(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/popular`, { params: { page, size } });
  }

  getReadyToCook(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/ready-to-cook`, { params: { page, size } });
  }

  getByUser(userId: string, page: number, size: number): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/user/${userId}`, {
      params: { page, size },
    });
  }

  getLiked(page: number, size: number): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/liked`, { params: { page, size } });
  }

  getRecentlyViewed(page: number, size: number): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${this.baseUrl}/recently-viewed`, {
      params: { page, size },
    });
  }

  getById(id: string): Observable<RecipeDetailsData> {
    return this.http.get<RecipeDetailsData>(`${this.baseUrl}/${id}`);
  }

  createRecipe(data: RecipeUpsertData): Observable<RecipeDetailsData> {
    return this.http.post<RecipeDetailsData>(this.baseUrl, data);
  }

  updateRecipe(id: string, data: RecipeUpsertData): Observable<RecipeDetailsData> {
    return this.http.put<RecipeDetailsData>(`${this.baseUrl}/${id}`, data);
  }

  setLike(recipeId: string, liked: boolean): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${recipeId}/like`, { liked });
  }

  addRecentlyViewed(recipeId: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${recipeId}/recently-viewed`, {});
  }

  deleteRecipe(recipeId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${recipeId}`);
  }
}
