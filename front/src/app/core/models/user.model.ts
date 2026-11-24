export type UserRole = 'USER' | 'ADMIN';

export interface User {
  id: string;
  username: string;
  email: string;
  emailVerified: boolean;
  biography: string | null;
  numberOfRecipes: number;
  role: UserRole;
  profilePictureId: string | null;
  locationId: number | null;
}

export interface UpdateUserRequest {
  username: string;
  biography: string | null;
  profilePictureId: string | null;
  locationId: number | null;
}
