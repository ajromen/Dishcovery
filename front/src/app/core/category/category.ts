export interface CategoryOption {
  id: number;
  name: string;
}

export interface MeasuringUnitData extends CategoryOption {
  abbreviation: string;
  unitType: string;
  factorToBase?: number;
}

export interface PreparationTypeData extends CategoryOption {
  timeRequired: boolean;
}

export interface RecipeFiltersData {
  dishTypes: CategoryOption[];
  mealTypes: CategoryOption[];
  diets: CategoryOption[];
  preparationTypes: PreparationTypeData[];
  measuringUnits: MeasuringUnitData[];
}

export type CategoryRequestType =
  | 'DISH_TYPE'
  | 'MEAL_TYPE'
  | 'DIET'
  | 'MEASURING_UNIT'
  | 'INGREDIENT_CATEGORY';

export interface CategoryRequestData {
  proposedName: string;
  explanation?: string | null;
  requestType: CategoryRequestType;
}

export interface CategoryRequestResult {
  id: number;
  proposedName: string;
  explanation?: string;
  requestType: CategoryRequestType;
  reviewStatus: string;
  requestedDate: string;
}
