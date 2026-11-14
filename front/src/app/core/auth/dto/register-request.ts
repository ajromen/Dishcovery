export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  country: string;
  region: string | null;
  city: string | null;
}
