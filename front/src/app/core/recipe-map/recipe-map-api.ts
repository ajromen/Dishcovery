import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';

export interface RecipeMapPoint {
  id: string;
  name: string;
  coverImageId: string;
  authorName: string;
  dishTypeName: string;
  mealTypeNames: string[];
  prepTime: number | null;
  rating: number;
  rateCount: number;
  latitude: number | null;
  longitude: number | null;
  locationName: string | null;
  countryName: string | null;
  regionName: string | null;
  authorLatitude: number | null;
  authorLongitude: number | null;
  authorLocationName: string | null;
  authorCountryName: string | null;
  authorRegionName: string | null;
  canPrepare: boolean;
}

@Injectable({ providedIn: 'root' }) //mogu da ga koriste svi nivoi iz cele aplikacije (od roota)
export class RecipeMapApi {
    private readonly http = inject(HttpClient); //vec instanciran http objekat (HttpClient - angular servis)

    getRecipes(): Observable<RecipeMapPoint[]> { //observable je u sustini obj koji predstavlja buduci odgovor
        return this.http.get<RecipeMapPoint[]>(`${API_URL}/home/map`)
    }

}