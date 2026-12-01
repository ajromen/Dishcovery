import { RecipeCardResponse } from "./recipe-card.model";

export interface RecipeCardPage{
    content:RecipeCardResponse[];
    totalElements:number;
    totalPages:number;
    page:number;
    size:number;
}