import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { API_URL } from '../api-config';

export interface IngredientSuggestion {
  id: number;
  name: string;
  brand?: string | null;
  categoryId?: number | null;
  categoryName?: string | null;
}

@Injectable({ providedIn: 'root' })
export class IngredientApi {
  private readonly http = inject(HttpClient);

  search(name: string): Observable<IngredientSuggestion[]> {
    const trimmed = name.trim();
    if (trimmed.length < 2) return of([]);

    return this.http.get<IngredientSuggestion[]>(`${API_URL}/ingredients`, {
      params: { name: trimmed },
    });
  }
}
