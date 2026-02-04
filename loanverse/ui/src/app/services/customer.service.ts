import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { PageResponse } from '../models/page.model';
import {
  LoanApplicationSummary,
  LoanSummary,
  LatestStateResponse,
  UserProfileDto,
  GetValidationsResponse,
  LoanDetailsDto,
  KfsDto,
  AccountStatementRequest,
  TransactionEntryDto,
  OpenAuctionItem,
  MyAuctionApplicationItem,
  ApplyAuctionRequestDto,
  PlaceBidRequestDto,
  LiveBiddingStatusDto,
} from '../models/customer.model';

@Injectable({
  providedIn: 'root',
})
export class CustomerService {
  constructor(private api: ApiService) {}

  /** GET /cust/get-user - current user profile */
  getUser(): Observable<UserProfileDto> {
    return this.api.get<UserProfileDto>('/cust/get-user');
  }

  /** GET /cust/get-loans - paginated running loans (no body = default page) */
  getLoans(params?: { page?: number; size?: number }): Observable<PageResponse<LoanSummary>> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    return this.api.get<PageResponse<LoanSummary>>('/cust/get-loans', Object.keys(p).length ? p : undefined);
  }

  /** GET /cust/get-loan-applications - paginated loan applications */
  getLoanApplications(params?: {
    page?: number;
    size?: number;
  }): Observable<PageResponse<LoanApplicationSummary>> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    return this.api.get<PageResponse<LoanApplicationSummary>>(
      '/cust/get-loan-applications',
      Object.keys(p).length ? p : undefined
    );
  }

  /** GET /cust/get-latest-state - latest incomplete application (throws if none) */
  getLatestIncompleteApplication(): Observable<LatestStateResponse> {
    return this.api.get<LatestStateResponse>('/cust/get-latest-state');
  }

  /** GET /cust/get-validations?loan_type= - validations for a loan type */
  getValidations(loanType: string): Observable<GetValidationsResponse> {
    return this.api.get<GetValidationsResponse>('/cust/get-validations', { loan_type: loanType });
  }

  /** POST /cust/save-loan-application-state - save or create draft application state */
  saveLoanApplicationState(params: {
    loanApplicationId?: number;
    loanType: string;
    stateJson: string;
  }): Observable<number> {
    return this.api.post<number>('/cust/save-loan-application-state', params);
  }

  /** POST /cust/apply-loan (application/json) - submit application with state only */
  applyLoan(stateJson: string): Observable<number> {
    return this.api.post<number>('/cust/apply-loan', { stateJson });
  }

  /** GET /cust/get-loan-application-id?loan_application_id= - full application (la, detail, income) for resume */
  getLoanApplicationFull(loanApplicationId: number): Observable<{ loan_application: { state?: string }; detail?: { loanType?: string }; income?: unknown }> {
    return this.api.get<{ loan_application: { state?: string }; detail?: { loanType?: string }; income?: unknown }>(
      '/cust/get-loan-application-id',
      { loan_application_id: loanApplicationId }
    );
  }

  /** GET /cust/get-loan-id?loan_id= - loan details */
  getLoanDetails(loanId: number): Observable<LoanDetailsDto> {
    return this.api.get<LoanDetailsDto>('/cust/get-loan-id', { loan_id: loanId });
  }

  /** GET /cust/get-kfs-id?loan_application_id= - KFS when status is kfs_ready */
  getKfs(loanApplicationId: number): Observable<KfsDto> {
    return this.api.get<KfsDto>('/cust/get-kfs-id', { loan_application_id: loanApplicationId });
  }

  /** POST /cust/send-kfs-response-id?loan_application_id= - accept or reject KFS */
  sendKfsResponse(loanApplicationId: number, accepted: boolean): Observable<void> {
    return this.api.post<void>('/cust/send-kfs-response-id', { accepted }, { loan_application_id: String(loanApplicationId) });
  }

  /** GET /cust/get-account-statement-id?loan_id=&page=&size=&start=&end= */
  getAccountStatement(req: AccountStatementRequest): Observable<PageResponse<TransactionEntryDto>> {
    const params: Record<string, string> = {
      loan_id: String(req.loanId),
      page: String(req.page ?? 0),
      size: String(req.size ?? 20),
    };
    if (req.start != null && req.start !== '') params['start'] = String(req.start);
    if (req.end != null && req.end !== '') params['end'] = String(req.end);
    return this.api.get<PageResponse<TransactionEntryDto>>('/cust/get-account-statement-id', params);
  }

  /** POST /cust/apply-loan (multipart) - submit with state + files. Part names: stateJson, address_proof, id_proof, itr_proof, pay_slip, bank_statement, etc. */
  applyLoanWithFiles(state: object, files: { [partName: string]: File | File[] }): Observable<number> {
    const formData = new FormData();
    formData.append('stateJson', JSON.stringify(state));
    for (const [name, fileOrList] of Object.entries(files)) {
      if (Array.isArray(fileOrList)) {
        fileOrList.forEach((f) => formData.append(name, f));
      } else if (fileOrList != null) {
        formData.append(name, fileOrList);
      }
    }
    return this.api.postMultipart<number>('/cust/apply-loan', formData);
  }

  /** GET /cust/get-open-auctions - auctions open for application (scheduled/live) */
  getOpenAuctions(params?: { page?: number; size?: number }): Observable<PageResponse<OpenAuctionItem>> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    return this.api.get<PageResponse<OpenAuctionItem>>('/cust/get-open-auctions', Object.keys(p).length ? p : undefined);
  }

  /** GET /cust/get-my-auctions - my auction applications */
  getMyAuctionApplications(params?: { page?: number; size?: number }): Observable<PageResponse<MyAuctionApplicationItem>> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    return this.api.get<PageResponse<MyAuctionApplicationItem>>('/cust/get-my-auctions', Object.keys(p).length ? p : undefined);
  }

  /** POST /cust/apply-auction - apply for an auction */
  applyAuction(body: ApplyAuctionRequestDto): Observable<number> {
    return this.api.post<number>('/cust/apply-auction', body);
  }

  /** GET /cust/auctions/:id - get auction details by id */
  getAuctionById(auctionId: number): Observable<OpenAuctionItem> {
    return this.api.get<OpenAuctionItem>(`/cust/auctions/${auctionId}`);
  }

  /** POST /cust/place-bid - place a bid on a live auction (requires approved application) */
  placeBid(auctionId: number, bidAmt: number): Observable<number> {
    return this.api.post<number>('/cust/place-bid', { auctionId, bidAmt });
  }

  /** GET /cust/live-bidding/:auctionId - live status and current highest (stateless) */
  getLiveBiddingStatus(auctionId: number): Observable<LiveBiddingStatusDto> {
    return this.api.get<LiveBiddingStatusDto>(`/cust/live-bidding/${auctionId}`);
  }

  /** POST /cust/live-bidding/:auctionId/bid - place bid (must be higher than current highest); returns new highest */
  placeBidLive(auctionId: number, bidAmt: number): Observable<number> {
    return this.api.post<number>(`/cust/live-bidding/${auctionId}/bid`, { auctionId, bidAmt });
  }
}
