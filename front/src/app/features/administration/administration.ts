import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Logo } from '../../shared/ui/logo/logo';

type CategoryKey =
  | 'reports'
  | 'allergens'
  | 'addition-requests'
  | 'diets'
  | 'dish-types'
  | 'ingredient-categories'
  | 'meal-types'
  | 'preparation-types';

@Component({
  selector: 'app-administration',
  templateUrl: './administration.html',
  styleUrl: './administration.css',
})
export class Administration {
  private router: Router;

  readonly categories: {
    key: CategoryKey;
    name: string;
    entity: string;
    description: string;
    icon: string;
    tone: string;
  }[] = [
    { key: 'reports', name: 'Content reports', entity: 'Report', description: 'Review reported recipes, comments and photos.', icon: 'CR', tone: 'coral' },
    {
      key: 'allergens',
      name: 'Allergens',
      entity: 'Allergen',
      description: 'Mark ingredients that may cause allergies.',
      icon: 'AL',
      tone: 'coral',
    },
    {
      key: 'addition-requests',
      name: 'Addition requests',
      entity: 'AdditionRequest',
      description: 'Review requests sent by users.',
      icon: 'AR',
      tone: 'blue',
    },
    {
      key: 'diets',
      name: 'Diets',
      entity: 'Diet',
      description: 'Define dietary preferences and restrictions.',
      icon: 'DI',
      tone: 'yellow',
    },
    {
      key: 'dish-types',
      name: 'Dish types',
      entity: 'DishType',
      description: 'Group recipes by dish type.',
      icon: 'DT',
      tone: 'coral',
    },
    {
      key: 'ingredient-categories',
      name: 'Ingredient categories',
      entity: 'IngredientCategory',
      description: 'Organize ingredients into clear groups.',
      icon: 'IC',
      tone: 'blue',
    },
    {
      key: 'meal-types',
      name: 'Meal types',
      entity: 'MealType',
      description: 'Breakfast, lunch, dinner, and snacks.',
      icon: 'MT',
      tone: 'yellow',
    },
    {
      key: 'preparation-types',
      name: 'Preparation types',
      entity: 'PreparationType',
      description: 'Cooking, baking, frying, and more.',
      icon: 'PT',
      tone: 'coral',
    },
  ];

  constructor(router: Router) {
    this.router = router;
  }

  selectCategory(key: CategoryKey): void {
    this.router.navigate(['/admin', key]);
  }
}
