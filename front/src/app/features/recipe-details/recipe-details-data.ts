import {
  RecipeAuthor,
  RecipeLocation,
  TagData,
} from '../../shared/ui/recipe-card/recipe-card-data';

export interface RecipeDetailsData {
  id: string;
  name: string;
  description?: string;
  coverImage: string;
  photos: string[];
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
  dishType: { id: string; name: string };
  tags: TagData[];
  isRemix: boolean;
  originalRecipe?: { id: string; name: string };
  modifyDescription?: string;
  ingredients: { id: number; name: string; brand?: string; amount: number | null; unit?: string }[];
  steps: {
    stepNumber: number;
    title: string;
    description: string;
    preparationType: string;
    duration?: number;
    photos: string[];
  }[];
}
