import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api/api-config';
import { RecipePage } from '../../shared/ui/recipe-card/recipe-card-data';
import { Observable } from 'rxjs';
import { RecipeDetailsData } from '../../features/recipe-details/recipe-details-data';

@Injectable({ providedIn: 'root' })
export class RecipeApi {
  private http = inject(HttpClient);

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

  getById(id: string) {
    return this.http.get<RecipeDetailsData>(`${API_URL}/recipes/${id}`);
  }
}
