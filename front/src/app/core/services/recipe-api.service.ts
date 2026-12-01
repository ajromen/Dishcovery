import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { RecipeCard } from "../../shared/ui/recipe-card/recipe-card";
import { API_URL } from "../api/api-config";
import { RecipeCardPage } from "../models/recipe-card-page.model";

@Injectable({
    providedIn:'root',
})
export class RecipeApi{
    private readonly http=inject(HttpClient);

    getNewest(page=0, size=8): Observable<RecipeCardPage>{
        return this.http.get<RecipeCardPage>(
            `${API_URL}/recipes/newest`,
            {
                params:{page,size}
            }
        )
    }

    getMostPopular(page=0,size=8):Observable<RecipeCardPage>{
        return this.http.get<RecipeCardPage>(
            `${API_URL}/recipes/popular`,
            {
                params:{page,size},
            }
        )
    }

    getReadyToCook(page=0,size=8):Observable<RecipeCardPage>{
        return this.http.get<RecipeCardPage>(
            `${API_URL}/recipes/ready-to-cook`,
            {
                params:{page,size}
            }
        )
    }
}