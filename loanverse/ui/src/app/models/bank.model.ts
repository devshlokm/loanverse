import { PageResponse } from './page.model';

/** Task type from backend (task_type enum) */
export type TaskType = 'loan_application' | 'auction_application' | 'field_task';

/** Task assigned to a bank user (loan_officer / field_officer) */
export interface Task {
  taskId: number;
  type: TaskType;
  dueDate: string;
  user?: { userId?: number; firstName?: string; lastName?: string; email?: string; role?: string } | null;
  logs?: string | null;
  status: string;
}

export type TaskPageResponse = PageResponse<Task>;

/** GET /bank/get-loan-task response (map with task, loan_application, detail, income, customer_profile, collateral) */
export interface LoanTaskData {
  task: Task;
  loan_application: { loanApplicationId?: number; status?: string; state?: string; createdAt?: string; [key: string]: unknown };
  detail: LoanApplicationDetailRef;
  income: IncomeDetailsRef | null;
  customer_profile: CustomerProfileRef | null;
  collateral?: CollateralRef | null;
}

export interface LoanApplicationDetailRef {
  loanApplicationId?: number;
  loanType?: string;
  loanAmount?: number;
  loanTenure?: number;
  rejectReason?: string | null;
  loanOfficerCheckList?: string | null;
  fieldCheckList?: string | null;
  addressProof?: string | null;
  idProof?: string | null;
  collateralId?: number | null;
  [key: string]: unknown;
}

export interface IncomeDetailsRef {
  loanApplicationId?: number;
  salariedOrSelfEmployed?: string;
  companyName?: string;
  grossAnnualIncome?: number;
  designation?: string;
  accountNo?: string;
  ifsc?: string;
  itrProof?: string | null;
  paySlip?: string | null;
  bankStatement?: string | null;
  [key: string]: unknown;
}

export interface CustomerProfileRef {
  userId?: number;
  user?: {
    firstName?: string;
    middleName?: string | null;
    lastName?: string;
    email?: string;
    phone?: string;
    [key: string]: unknown;
  };
  dateOfBirth?: string;
  pan?: string | null;
  aadhar?: string | null;
  address?: {
    addressLine1?: string;
    addressLine2?: string | null;
    pincode?: string;
    city?: string;
    state?: string;
    [key: string]: unknown;
  } | null;
  [key: string]: unknown;
}

export interface CollateralRef {
  collateralId?: number;
  collateralType?: string;
  valuation?: number;
  valuationDocument?: string | null;
  nocDocument?: string | null;
  [key: string]: unknown;
}

/** POST /bank/loan-application-response request */
export interface LoanApplicationDecisionRequest {
  taskId: number;
  approve: boolean;
  cibilScore?: number | null;
  rejectReason?: string | null;
  loanChecklist?: string | null;
}

/** GET /bank/get-field-task response */
export interface FieldTaskResponseDto {
  taskId: number;
  loanApplicationId: number;
  fieldOfficerChecklist: Record<string, string>;
  message?: string;
  user?: CustomerProfileRef | null;
}

/** POST /bank/field-task-response: responseJson can include field_check_list and doc keys; optional files as multipart */
export interface FieldTaskResponseRequest {
  taskId: number;
  responseJson: string;
}

/** GET /bank/get-auction-task response */
export interface AuctionTaskData {
  task: Task;
  auction_application: AuctionApplicationRef;
  auction: AuctionRef;
}

export interface AuctionApplicationRef {
  auctionApplicationId?: number;
  auctionId?: number;
  userId?: number;
  status?: string;
  documentPath?: string | null;
  netWorthCertificateDocument?: string | null;
  identityProofDocument?: string | null;
  createdAt?: string;
  [key: string]: unknown;
}

export interface AuctionRef {
  auctionId?: number;
  status?: string;
  startingTime?: string;
  endingTime?: string;
  [key: string]: unknown;
}

/** Collateral status from backend */
export type CollateralStatusType = 'under_review' | 'active' | 'eligible_for_auction' | 'released';

/** Collateral type from backend */
export type CollateralTypeName = 'property' | 'auto' | 'jewellery' | 'securities';

/** GET /bank/get-collateral-data item */
export interface CollateralListItem {
  collateralId: number;
  status?: CollateralStatusType;
  collateralType?: CollateralTypeName;
  valuation?: number;
  createdAt?: string;
  branch?: { branchId?: number; [key: string]: unknown } | null;
  loan?: { loanId?: number; status?: string; [key: string]: unknown } | null;
  [key: string]: unknown;
}

/** Query params for GET /bank/get-collateral-data (@ModelAttribute) */
export interface CollateralFilterParams {
  status?: string;
  type?: string;
  branchId?: number;
  minValuation?: number;
  maxValuation?: number;
  from?: string;
  to?: string;
  hasLoan?: boolean;
  page?: number;
  size?: number;
  sort?: string;
}

/** GET /bank/get-loan-data item */
export interface BankLoanListItem {
  loanId: number;
  totalOutstanding?: number;
  totalLimit?: number;
  currentInterestRate?: number;
  status?: string;
  createdAt?: string;
  branch?: { branchId?: number; [key: string]: unknown } | null;
  user?: { userId?: number; [key: string]: unknown } | null;
  [key: string]: unknown;
}

/** Query params for GET /bank/get-loan-data */
export interface LoanFilterParams {
  userId?: number;
  branchId?: number;
  status?: string;
  from?: string;
  to?: string;
  minOutstanding?: number;
  maxOutstanding?: number;
  ltvMin?: number;
  ltvMax?: number;
  page?: number;
  size?: number;
  sort?: string;
}

/** Auction status from backend (bank context; customer.model also has AuctionStatusType) */
export type BankAuctionStatusType = 'scheduled' | 'canceled' | 'live' | 'completed';

/** GET /bank/get-auction-data item (Auction entity) */
export interface AuctionListItem {
  auctionId?: number;
  collateralId?: number;
  collateral?: { collateralId?: number; collateralType?: string; valuation?: number; status?: string; [key: string]: unknown } | null;
  minBidValue?: number;
  startingTime?: string;
  endingTime?: string;
  createdAt?: string;
  status?: BankAuctionStatusType;
  [key: string]: unknown;
}

/** Query params for GET /bank/get-auction-data */
export interface AuctionFilterParams {
  status?: string;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}

/** POST /bank/schedule-new-auctions (AuctionController) body */
export interface ScheduleAuctionRequest {
  collateralId: number;
  minBidValue: number;
  startingTime: string; // ISO datetime
  endingTime: string;
  status: 'scheduled';
}
