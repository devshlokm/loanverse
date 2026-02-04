/**
 * Admin API models aligned with backend DTOs.
 */

export interface UserSummary {
  userId: number;
  firstName: string;
  middleName?: string;
  lastName: string;
  email: string;
  phone: string;
  role: string;
  status: boolean | null;
}

export interface LogItem {
  logId: number;
  userId: number | null;
  action: string;
  timeStamp: string; // ISO date-time
}

export interface AdminPageResponse<T> {
  items: T[];
  page: number;
  size: number;
  total: number;
}

export interface GetUsersFilters {
  role?: string;
  status?: boolean;
  email?: string;
  phone?: string;
  name?: string;
}

export interface GetUsersParams {
  filters?: GetUsersFilters;
  page?: number;
  size?: number;
}

export interface GetLogsFilters {
  userId?: number;
  from?: string; // ISO date-time
  to?: string;
  actionLike?: string;
}

export interface GetLogsParams {
  filters?: GetLogsFilters;
  page?: number;
  size?: number;
}

export interface GetConfigResponse {
  config: AppConfig;
  etag: string;
}

export interface AppConfig {
  version?: string;
  benchmarks?: { rbi_repo_rate_percent?: number };
  interest_calculation?: { eblr_formula?: string; final_formula?: string };
  loan_products?: Record<string, LoanProductConfig>;
}

export interface LoanProductConfig {
  rates?: { eblr_spread_bps?: number; floor_rate?: number; ceiling_rate?: number };
  validations?: Record<string, number | boolean | null>;
  risk_adjustments?: {
    credit_score_bps?: Array<{ min: number; max: number; bps: number }>;
    age_bps?: Array<{ min: number; max: number; bps: number }>;
    employment_bps?: Record<string, number>;
    ltv_bps?: Array<{ max_ltv?: number; bps: number }>;
  };
}

// Add new user (bank employee)
export interface AddNewUserRequest {
  user: {
    firstName: string;
    middleName?: string;
    lastName: string;
    email: string;
    phone: string;
    password: string;
    role: string;
    status?: boolean;
  };
  bankEmployee: {
    branchId: number;
    empDesignation: string;
  };
}

export interface ModifyUserRequest {
  userId: number;
  updates: {
    role?: string;
    status?: boolean;
    resetPassword?: boolean;
    bankEmployee?: { branchId?: number; empDesignation?: string };
  };
}

export interface ArchiveUserRequest {
  userId: number;
}

export interface UpdateConfigRequest {
  config: AppConfig;
  ifMatch?: string;
}
