import { CategoryOption } from '../category/category';

export type PreparationTimeUnit = 'MINUTES' | 'HOURS';

export interface RecipeSearchRequest {
  name: string;
  dishTypeIds: number[];
  dietIds: number[];
  mealTypeIds: number[];
  preparationTypeIds: number[];
  excludedAllergenIds: number[];
  minPrepTime: number | null;
  maxPrepTime: number | null;
  minPrepTimeUnit: PreparationTimeUnit;
  maxPrepTimeUnit: PreparationTimeUnit;
  usePantry: boolean;
  availableIngredientIds: number[] | null;
  maxMissingIngredients: number;
  page: number;
  size: number;
}

export interface SearchFilterOptions {
  dishTypes: CategoryOption[];
  diets: CategoryOption[];
  mealTypes: CategoryOption[];
  preparationTypes: CategoryOption[];
  allergens: CategoryOption[];
}
