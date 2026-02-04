/**
 * Mirrors backend ApiResponse<T> and ErrorResponse.
 */
export interface ApiResponse<T> {
  success: boolean;
  data: T | null;
  message?: string;
  error?: ErrorResponse;
}

export interface ErrorResponse {
  code: string;
  message: string;
}
