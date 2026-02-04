/**
 * User roles aligned with backend UserRole enum.
 */
export type UserRole =
  | 'customer'
  | 'admin'
  | 'management'
  | 'loan_officer'
  | 'field_officer';

export interface JwtLoginResponse {
  token: string;
  role: string;
}

export interface CurrentUser {
  userId: number;
  role: UserRole;
}
