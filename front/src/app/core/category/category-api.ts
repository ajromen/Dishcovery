import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_URL } from '../api-config';
import {
  CategoryOption,
  CategoryRequestData,
  CategoryRequestResult,
  MeasuringUnitData,
  PreparationTypeData,
  RecipeFiltersData,
} from './category';

@Injectable({ providedIn: 'root' })
export class CategoryApi {
  private readonly http = inject(HttpClient);

  private getFilters(): Observable<RecipeFiltersData> {
    return this.http.get<RecipeFiltersData>(`${API_URL}/recipe-filters`);
  }

  getDishTypes(): Observable<CategoryOption[]> {
    return this.getFilters().pipe(map((filters) => filters.dishTypes ?? []));
  }

  getMealTypes(): Observable<CategoryOption[]> {
    return this.getFilters().pipe(map((filters) => filters.mealTypes ?? []));
  }

  getDiets(): Observable<CategoryOption[]> {
    return this.getFilters().pipe(map((filters) => filters.diets ?? []));
  }

  getMeasuringUnits(): Observable<MeasuringUnitData[]> {
    return this.http.get<MeasuringUnitData[]>(`${API_URL}/measuring-units`);
  }

  getPreparationTypes(): Observable<PreparationTypeData[]> {
    return this.getFilters().pipe(map((filters) => filters.preparationTypes ?? []));
  }

  requestCategory(data: CategoryRequestData): Observable<CategoryRequestResult> {
    return this.http.post<CategoryRequestResult>(`${API_URL}/addition-requests`, data);
  }
}
