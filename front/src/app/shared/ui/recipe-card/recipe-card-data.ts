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

export interface LikeToggle {
  recipeId: string;
  liked: boolean;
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
  location?: string;
  isRemix: boolean;
  originalRecipeId?: string;
  author: RecipeAuthor;
  tags: TagData[];
  pantry?: PantryMatch;
}
