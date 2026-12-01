import { NumberSymbol } from "@angular/common";

export interface MissingIngredient{
    id:number;
    name:string;
}

export interface RecipeCardResponse{
    id:string;
    name:string;
    prepTime:number|null;
    coverImageId:string|null;
    rating:number;
    likesCount:number;
    tags:string[];
    ingredientsChecked:boolean;
    totalIngredientCount:number;
    availableIngredientCount:number;
    canPrepare:boolean;
    missingIngredients:MissingIngredient[];

}