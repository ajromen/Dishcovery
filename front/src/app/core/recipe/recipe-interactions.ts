export interface RecipeRating {
  average: number;
  count: number;
  userRating: number | null;
}

export interface CommentPhoto { id: string; url: string; }

export interface RecipeComment {
  id: number;
  parentId: number | null;
  text: string;
  authorId: string;
  username: string;
  authorRating: number | null;
  createdAt: string;
  updatedAt: string | null;
  deleted: boolean;
  photos: CommentPhoto[];
}

export interface CommentNode extends RecipeComment { replies: CommentNode[]; }
export type CommentOrder = 'newest' | 'oldest';
