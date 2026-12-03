export type TagKind = 'dishType' | 'mealType' | 'diet' | 'allergen';

export interface TagData {
  id: string;
  name: string;
  kind: TagKind;
}

export interface PantryMatch {
  owned: number;
  total: number;
  missing: string[];
}

export interface RecipeAuthor {
  id: string;
  username: string;
  profilePicture?: string;
}

export interface RecipeLocation {
  id: number;
  country: string;
  region?: string;
  city?: string;
}

export interface RecipeCardData {
  id: string;
  name: string;
  coverImage: string;
  prepTime?: number;
  rating: number;
  rateCount: number;
  favoritesCount: number;
  liked: boolean;
  portions: number;
  description?: string;
  location?: RecipeLocation;
  isRemix: boolean;
  originalRecipeId?: string;
  author: RecipeAuthor;
  tags: TagData[];
  pantry?: PantryMatch;
}

export interface RecipePage {
  content: RecipeCardData[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface RecipeNamedRef {
  id: string;
  name: string;
}

export interface RecipeIngredient {
  id: number;
  name: string;
  brand?: string;
  amount: number | null;
  unit?: string;
  inPantry?: boolean;
}

export interface RecipeStep {
  stepNumber: number;
  title: string;
  description: string;
  preparationType: string;
  duration?: number;
  photos: string[];
}

export interface RecipeDetailsData {
  id: string;
  name: string;
  description?: string;
  coverImage: string;
  photos: string[];
  prepVideo?: string;
  prepTime?: number;
  cookingTime?: number;
  portions: number;
  rating: number;
  rateCount: number;
  favoritesCount: number;
  liked: boolean;
  createdAt: string;
  author: RecipeAuthor;
  location?: RecipeLocation;
  dishType: RecipeNamedRef;
  tags: TagData[];
  isRemix: boolean;
  originalRecipe?: RecipeNamedRef;
  modifyDescription?: string;
  ingredients: RecipeIngredient[];
  steps: RecipeStep[];
}

export interface RecipeIngredientInput {
  name: string;
  brand?: string | null;
  quantity: number | null;
  unitId: number | null;
}

export interface RecipeStepInput {
  title: string;
  description?: string | null;
  preparationTypeId: number;
  duration: number | null;
  photoIds: string[];
}

export interface RecipeUpsertData {
  name: string;
  description?: string | null;
  portions: number;
  prepTime?: number | null;
  prepVideo?: string | null;
  dishTypeId: number;
  mealTypeIds: number[];
  dietIds: number[];
  ingredients: RecipeIngredientInput[];
  steps: RecipeStepInput[];
  imageIds: string[];
  coverImageId: string;
  country?: string | null;
  region?: string | null;
  city?: string | null;
  originalRecipeId?: string | null;
  modifyDescription?: string | null;
}
