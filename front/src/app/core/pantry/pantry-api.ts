import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api-config';
import { IngredientSuggestion } from '../recipe/ingredient-api';

export interface PantryEntry {
  id: number;
  ingredientId: number;
  ingredientName: string;
  brand: string | null;
  quantity: number | null;
  unitId: number | null;
  unitName: string | null;
  unitAbbreviation: string | null;
  expiryDate: string | null;
}
export interface PantryInput {
  ingredientId: number;
  brand: string | null;
  quantity: number | null;
  unitId: number | null;
  expiryDate: string | null;
}

@Injectable({ providedIn: 'root' })
export class PantryApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/pantry`;
  list() { return this.http.get<PantryEntry[]>(this.url); }
  ingredients(name = '') { return this.http.get<IngredientSuggestion[]>(`${this.url}/ingredients`, { params: { name } }); }
  add(entry: PantryInput) { return this.http.post<PantryEntry>(this.url, entry); }
  update(id: number, entry: PantryInput) { return this.http.put<PantryEntry>(`${this.url}/${id}`, entry); }
  remove(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }
}

export function pantryError(error: HttpErrorResponse, fallback: string): string {
  if (error.status === 401) return 'Please sign in again.';
  if (error.status === 404) return 'The pantry entry or selected ingredient is no longer available. Refresh the list.';
  return error.error?.detail || fallback;
}
