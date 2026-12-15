import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api-config';
import { CommentOrder, RecipeComment, RecipeRating } from './recipe-interactions';

@Injectable({ providedIn: 'root' })
export class RecipeInteractionApi {
  private readonly http = inject(HttpClient);
  private url(recipeId: string): string { return `${API_URL}/recipes/${recipeId}`; }

  getRating(recipeId: string) {
    return this.http.get<RecipeRating>(`${this.url(recipeId)}/rating`);
  }

  rate(recipeId: string, value: number) {
    return this.http.put<RecipeRating>(`${this.url(recipeId)}/rating`, { value });
  }

  comments(recipeId: string, sort: CommentOrder) {
    return this.http.get<RecipeComment[]>(`${this.url(recipeId)}/comments`, { params: { sort } });
  }

  saveComment(recipeId: string, id: number | null, text: string, parentId: number | null,
              retainedImageIds: string[], files: File[]) {
    const body = new FormData();
    body.append('comment', new Blob([JSON.stringify({ text, parentId, retainedImageIds })], { type: 'application/json' }));
    files.forEach(file => body.append('photos', file, file.name));
    return id === null
      ? this.http.post<RecipeComment>(`${this.url(recipeId)}/comments`, body)
      : this.http.put<RecipeComment>(`${this.url(recipeId)}/comments/${id}`, body);
  }

  deleteComment(recipeId: string, id: number) {
    return this.http.delete<void>(`${this.url(recipeId)}/comments/${id}`);
  }
}

export function interactionError(error: HttpErrorResponse, fallback: string): string {
  if (error.status === 401) return 'Please sign in again to continue.';
  if (error.status === 403) return 'You can only change your own comments.';
  if (error.status === 413) return 'Photos are too large. Use images up to 5 MB each.';
  if (error.status === 415) return 'Only JPEG, PNG and WebP photos are supported.';
  if (error.status === 404) return 'This recipe or comment is no longer available. Reload the page.';
  return error.error?.detail || fallback;
}
