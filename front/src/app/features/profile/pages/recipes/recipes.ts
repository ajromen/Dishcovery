import { Component } from '@angular/core';
import { RecipeCard } from '../../../../shared/ui/recipe-card/recipe-card';
import { RecipeCardData } from '../../../../shared/ui/recipe-card/recipe-card-data';

@Component({
  imports: [RecipeCard],
  selector: 'app-recipes',
  styleUrl: './recipes.css',
  templateUrl: './recipes.html',
})
export class Recipes {
  protected readonly recipes: RecipeCardData[] = Array.from({ length: 5 }, (_, index) => ({
    id: `preview-${index}`,
    name: 'Steak with vegetables',
    coverImage: '/stakeReal.png',
    prepTime: 15,
    rating: 3.3,
    rateCount: 12,
    favoritesCount: 1200,
    liked: index % 2 === 0,
    portions: 2,
    description:
      'The Roman classic: silky egg and cheese sauce, crispy pancetta and plenty of black pepper..',
    location: 'Serbia',
    isRemix: true,
    author: { id: '5696b97a-673a-49db-a2b5-522b72b91d8e', username: 'admin' },
    tags: [
      { id: '1', name: 'Meat dish', kind: 'dishType' },
      { id: '2', name: 'Lunch', kind: 'mealType' },
      { id: '3', name: 'Non-vegetarian', kind: 'diet' },
      { id: '4', name: 'Gluten', kind: 'allergen' },
      { id: '5', name: 'Dinner', kind: 'mealType' },
      { id: '6', name: 'Dairy', kind: 'allergen' },
      { id: '7', name: 'Peanuts', kind: 'allergen' },
    ],
    pantry: { owned: 5, total: 6, missing: ['Spinach'] },
  }));
}
