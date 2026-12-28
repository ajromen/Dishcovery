import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api-config';

export interface ShoppingListItem {
  id: number;
  ingredientId: number;
  ingredientName: string;
  quantity: number | null;
  unitId: number | null;
  unitName: string | null;
  unitAbbreviation: string | null;
  bought: boolean;
}
export interface ShoppingList {
  id: number;
  name: string;
  creationTime: string;
  shoppingDate: string | null;
  shoppingTime: string | null;
  permanentlyActive: boolean;
  archived: boolean;
  items: ShoppingListItem[];
}
export interface ShoppingListInput {
  name: string;
  shoppingDate: string | null;
  shoppingTime: string | null;
  permanentlyActive: boolean;
}
export type RecipeIngredientSelection = 'SELECTED' | 'MISSING' | 'ALL';
export interface AddRecipeToShoppingListInput {
  recipeId: string;
  portions: number;
  selection: RecipeIngredientSelection;
  recipeIngredientIds?: number[];
  listId?: number;
  newList?: ShoppingListInput;
}
export interface ShoppingItemInput { quantity: number; unitId: number; }

@Injectable({ providedIn: 'root' })
export class ShoppingListApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/shopping-lists`;
  list(archived?: boolean) {
    return this.http.get<ShoppingList[]>(this.url, { params: archived === undefined ? {} : { archived } });
  }
  addFromRecipe(input: AddRecipeToShoppingListInput) {
    return this.http.post<ShoppingList>(`${this.url}/from-recipe`, input);
  }
  get(id: number) { return this.http.get<ShoppingList>(`${this.url}/${id}`); }
  create(input: ShoppingListInput) { return this.http.post<ShoppingList>(this.url, input); }
  update(id: number, input: ShoppingListInput) { return this.http.put<ShoppingList>(`${this.url}/${id}`, input); }
  addItem(id: number, input: ShoppingItemInput & { ingredientId: number }) {
    return this.http.post<ShoppingList>(`${this.url}/${id}/items`, input);
  }
  updateItem(id: number, itemId: number, input: ShoppingItemInput) {
    return this.http.put<ShoppingList>(`${this.url}/${id}/items/${itemId}`, input);
  }
  removeItem(id: number, itemId: number) { return this.http.delete<ShoppingList>(`${this.url}/${id}/items/${itemId}`); }
  setBought(id: number, itemId: number, bought: boolean) {
    return this.http.patch<ShoppingList>(`${this.url}/${id}/items/${itemId}/bought`, { bought });
  }
  buyAll(id: number) { return this.http.patch<ShoppingList>(`${this.url}/${id}/items/bought`, {}); }
  copy(id: number, input: ShoppingListInput) {
    return this.http.post<ShoppingList>(`${this.url}/${id}/copy`, input);
  }
  reactivate(id: number) { return this.http.patch<ShoppingList>(`${this.url}/${id}/reactivate`, {}); }
  archive(id: number) { return this.http.patch<ShoppingList>(`${this.url}/${id}/archive`, {}); }
}

export function shoppingError(error: HttpErrorResponse): string {
  if (error.status === 401) return 'Please sign in again.';
  if (error.status === 404) return 'This list or ingredient is no longer available, or does not belong to you.';
  if (error.status === 409) return 'This list has changed or is archived. Refresh it before continuing.';
  if (error.status === 0) return 'Could not connect to the server. Please try again.';
  return typeof error.error?.detail === 'string' ? error.error.detail : 'Could not save your changes. Please try again.';
}
