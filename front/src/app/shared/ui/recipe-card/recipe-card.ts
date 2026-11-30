import { Component, input } from '@angular/core';
import { RecipeCardResponse } from '../../../core/models/recipe-card.model';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-recipe-card',
  styleUrl: './recipe-card.css',
  templateUrl: './recipe-card.html',
})
export class RecipeCard {
  readonly recipeId = input<string>('preview');
  readonly recipe = input<RecipeCardResponse | null>(null);
}
