import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api/api-config';
import { RecipePage } from '../../shared/ui/recipe-card/recipe-card-data';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class RecipeApi {
  private http = inject(HttpClient);

  getNewest(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${API_URL}/recipes/newest`, {
      params: { page, size },
    });
  }

  getMostPopular(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${API_URL}/recipes/popular`, {
      params: { page, size },
    });
  }

  getReadyToCook(page = 0, size = 8): Observable<RecipePage> {
    return this.http.get<RecipePage>(`${API_URL}/recipes/ready-to-cook`, {
      params: { page, size },
    });
  }

  byUser(userId: string, page: number, size: number) {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<RecipePage>(`${API_URL}/recipes/user/${userId}`, { params });
  }

  likedByCurrentUser(page: number, size: number) {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<RecipePage>(`${API_URL}/recipes/liked`, { params });
  }

  setLike(recipeId: string, liked: boolean) {
    return this.http.put(`${API_URL}/recipes/${recipeId}/like`, { liked });
  }

  recentlyViewedByCurrentUser(page: number, size: number) {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<RecipePage>(`${API_URL}/recipes/recently-viewed`, { params });
  }

  addRecentlyViewed(recipeId: string): Observable<void> {
    return this.http.post<void>(`${API_URL}/${recipeId}/recently-viewed`, {});
  }
}
