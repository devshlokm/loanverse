import { PageResponse } from './page.model';

/** Loan application status from backend */
export type LoanApplicationStatus =
  | 'incomplete'
  | 'under_review_loan_officer'
  | 'under_review_field_officer'
  | 'under_review_branch_manager'
  | 'rejected'
  | 'kfs_ready'
  | 'disbursed';

/** Loan status from backend */
export type LoanStatusType = 'month_delay_1' | 'month_delay_2' | 'npa' | 'closed' | 'normal';

export interface LoanApplicationSummary {
  loanApplicationId: number;
  status: LoanApplicationStatus;
  state?: string;
  createdAt: string;
  loanType?: string;
  loanAmount?: number;
  loanTenure?: number;
}

export interface LoanSummary {
  loanId: number;
  totalOutstanding: number;
  totalLimit: number;
  currentInterestRate: number;
  status: LoanStatusType;
  createdAt: string;
  ltvRatio?: number;
}

export interface LatestStateResponse {
  loanApplicationId: number;
  status: LoanApplicationStatus;
  stateJson?: string;
  createdAt: string;
  updatedAt?: string;
}

export interface UserProfileDto {
  userId: number;
  firstName: string;
  middleName?: string;
  lastName: string;
  email: string;
  phone: string;
  dateOfBirth?: string;
  pan?: string;
  aadhar?: string;
  addressLine1?: string;
  addressLine2?: string;
  pincode?: string;
  city?: string;
  state?: string;
}

/** Validations for a loan type from backend config */
export interface LoanValidationsDto {
  min_age_years?: number;
  max_age_at_maturity_years?: number;
  min_loan_amount?: number;
  max_loan_amount?: number;
  min_tenure_months?: number;
  max_tenure_months?: number;
  max_moratorium_months?: number;
  max_ltv_percent?: number | null;
  collateral_required?: boolean;
}

export interface GetValidationsResponse {
  loanType: string;
  validations: LoanValidationsDto;
}

/** Loan details from GET /cust/get-loan-id */
export interface LoanDetailsDto {
  loanId: number;
  totalOutstanding: number;
  totalLimit: number;
  currentInterestRate: number;
  status: LoanStatusType;
  monthlyEmi: number;
  totalCredits: number;
  totalDebits: number;
}

/** KFS from GET /cust/get-kfs-id */
export interface KfsDto {
  loanApplicationId: number;
  loanAmount: number;
  loanTenure: number;
  loanInterestRate: number;
  repaymentSchedule?: string;
  monthlyEmi: number;
}

/** Transaction entry for account statement */
export interface TransactionEntryDto {
  transactionId: number;
  amount: number;
  type: 'credit' | 'debit';
  description?: string;
  timeStamp: string;
}

/** Request for GET /cust/get-account-statement-id (sent as body for GET) */
export interface AccountStatementRequest {
  loanId: number;
  start?: string;
  end?: string;
  page?: number;
  size?: number;
}

/** Auction status from backend */
export type AuctionStatusType = 'scheduled' | 'canceled' | 'live' | 'completed';

/** Open auction item from GET /cust/get-open-auctions */
export interface OpenAuctionItem {
  auctionId?: number;
  collateralId?: number;
  minBidValue?: number;
  startingTime?: string;
  endingTime?: string;
  status?: AuctionStatusType;
  createdAt?: string;
}

/** Auction application status from backend */
export type AuctionApplicationStatusType = 'incomplete' | 'under_review' | 'approved' | 'rejected';

/** My auction application from GET /cust/get-my-auctions */
export interface MyAuctionApplicationItem {
  auctionApplicationId?: number;
  auctionId?: number;
  status?: AuctionApplicationStatusType;
  createdAt?: string;
  auction?: OpenAuctionItem;
}

/** Request for POST /cust/apply-auction */
export interface ApplyAuctionRequestDto {
  auctionId: number;
  netWorthCertificateDocument: string;
  identityProofDocument: string;
  termsAndCondition: boolean;
  state?: string;
}

/** Request for POST /cust/place-bid */
export interface PlaceBidRequestDto {
  auctionId: number;
  bidAmt: number;
}

/** Live bidding status from GET /cust/live-bidding/:id */
export interface LiveBiddingStatusDto {
  auctionId: number;
  status: string;
  minBidValue: number;
  currentHighestBid: number | null;
  endingTime: string;
  applicationApproved: boolean;
  canBid: boolean;
}
