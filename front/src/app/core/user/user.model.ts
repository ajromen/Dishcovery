export type UserRole = 'USER' | 'ADMIN';

export interface UserLocation {
  id: number;
  country: string;
  region: string | null;
  city: string | null;
}

// UserResponse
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
  location: UserLocation | null;
}

// UpdateUserRequest
export interface UpdateUserRequest {
  username: string;
  biography: string | null;
  profilePictureId: string | null;
  locationId: number | null;
}

// UpdateLocationRequest
export interface UpdateLocationRequest {
  country: string;
  region: string | null;
  city: string | null;
}
