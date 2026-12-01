import { Component, input } from '@angular/core';
import { RecipeCardResponse } from '../../../core/models/recipe-card.model';
import { RouterLink } from '@angular/router';
import { API_URL } from '../../../core/api/api-config';
@Component({
  imports: [RouterLink],
  selector: 'app-recipe-card',
  styleUrl: './recipe-card.css',
  templateUrl: './recipe-card.html',
})
export class RecipeCard {
  readonly recipeId = input<string>('preview');
  readonly recipe = input<RecipeCardResponse | null>(null);
  protected readonly apiUrl=API_URL;


  protected  ingredientPercentage():number{
    const card=this.recipe();

    if (!card?.ingredientsChecked|| !card?.totalIngredientCount || !card?.availableIngredientCount){
      return 0;
    }
    return Math.round(
      card.availableIngredientCount/card.totalIngredientCount *100);
    
    
  }
}
