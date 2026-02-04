/**
 * Spring Page<T> response shape from backend (paged lists).
 */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first?: boolean;
  last?: boolean;
  numberOfElements?: number;
}

/**
 * Request payload for paged endpoints (PageReq).
 */
export interface PageReq {
  page?: number;
  size?: number;
}
