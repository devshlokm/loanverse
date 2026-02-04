import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import {
  TaskPageResponse,
  Task,
  LoanTaskData,
  FieldTaskResponseDto,
  FieldTaskResponseRequest,
  AuctionTaskData,
  LoanApplicationDecisionRequest,
  CollateralFilterParams,
  CollateralListItem,
  LoanFilterParams,
  BankLoanListItem,
  AuctionFilterParams,
  AuctionListItem,
  ScheduleAuctionRequest,
} from '../models/bank.model';
import { PageResponse } from '../models/page.model';
import { LoanDetailsDto, TransactionEntryDto } from '../models/customer.model';

@Injectable({
  providedIn: 'root',
})
export class BankService {
  constructor(private api: ApiService) {}

  /** GET /bank/get-tasks */
  getTasks(params?: { page?: number; size?: number }): Observable<TaskPageResponse> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    return this.api.get<TaskPageResponse>(
      '/bank/get-tasks',
      Object.keys(p).length ? p : undefined
    );
  }

  /** GET /bank/get-task */
  getTask(taskId: number): Observable<Task> {
    return this.api.get<Task>('/bank/get-task', { task_id: String(taskId) });
  }

  /** POST /bank/assign-field-task */
  assignFieldTask(taskId: number): Observable<void> {
    return this.api.post<void>('/bank/assign-field-task', { taskId });
  }

  /** GET /bank/get-loan-task */
  getLoanTask(taskId: number): Observable<LoanTaskData> {
    return this.api.get<LoanTaskData>('/bank/get-loan-task', { task_id: String(taskId) });
  }

  /** GET /bank/get-field-task */
  getFieldTask(taskId: number): Observable<FieldTaskResponseDto> {
    return this.api.get<FieldTaskResponseDto>('/bank/get-field-task', { task_id: String(taskId) });
  }

  /** GET /bank/get-auction-task */
  getAuctionTask(taskId: number): Observable<AuctionTaskData> {
    return this.api.get<AuctionTaskData>('/bank/get-auction-task', { task_id: String(taskId) });
  }

  /** POST /bank/loan-application-response */
  loanApplicationResponse(req: LoanApplicationDecisionRequest): Observable<void> {
    return this.api.post<void>('/bank/loan-application-response', req);
  }

  /** POST /bank/field-task-response (JSON only) */
  fieldTaskResponse(req: FieldTaskResponseRequest): Observable<FieldTaskResponseDto> {
    return this.api.post<FieldTaskResponseDto>('/bank/field-task-response', req);
  }

  /** POST /bank/field-task-response (multipart with files) */
  fieldTaskResponseMultipart(formData: FormData): Observable<FieldTaskResponseDto> {
    return this.api.postMultipart<FieldTaskResponseDto>('/bank/field-task-response', formData);
  }

  /** POST /bank/auction-application-response (query params) */
  auctionApplicationResponse(auctionApplicationId: number, approve: boolean): Observable<void> {
    return this.api.post<void>(
      `/bank/auction-application-response?auction_application_id=${auctionApplicationId}&approve=${approve}`,
      {}
    );
  }

  /** Download file by OID (returns blob). Use triggerBlobDownload in next() to start the download. */
  getFileBlob(oid: number | string): Observable<Blob> {
    return this.api.getBlob(`/bank/file/${oid}`);
  }

  /** Trigger browser download of a blob. Link is appended to DOM so click works in all browsers. */
  triggerBlobDownload(blob: Blob, filename: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.style.display = 'none';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setTimeout(() => URL.revokeObjectURL(url), 200);
  }

  /** GET /bank/get-collateral-data (query params from CollateralFilterParams) */
  getCollateralData(params: CollateralFilterParams): Observable<PageResponse<CollateralListItem>> {
    const p: Record<string, string> = {};
    if (params?.page != null) p['page'] = String(params.page);
    if (params?.size != null) p['size'] = String(params.size);
    if (params?.status != null && params.status !== '') p['status'] = params.status;
    if (params?.type != null && params.type !== '') p['type'] = params.type;
    if (params?.branchId != null) p['branchId'] = String(params.branchId);
    if (params?.minValuation != null) p['minValuation'] = String(params.minValuation);
    if (params?.maxValuation != null) p['maxValuation'] = String(params.maxValuation);
    if (params?.from != null && params.from !== '') p['from'] = params.from;
    if (params?.to != null && params.to !== '') p['to'] = params.to;
    if (params?.hasLoan != null) p['hasLoan'] = String(params.hasLoan);
    if (params?.sort != null && params.sort !== '') p['sort'] = params.sort;
    return this.api.get<PageResponse<CollateralListItem>>('/bank/get-collateral-data', Object.keys(p).length ? p : undefined);
  }

  /** POST /bank/issue-noc/{id} */
  issueNoc(collateralId: number): Observable<void> {
    return this.api.post<void>(`/bank/issue-noc/${collateralId}`, {});
  }

  /** GET /bank/get-loan-data (query params) */
  getLoans(req: LoanFilterParams): Observable<PageResponse<BankLoanListItem>> {
    const p = req ?? {};
    const params: Record<string, string> = {};
    if (p.userId != null) params['userId'] = String(p.userId);
    if (p.branchId != null) params['branchId'] = String(p.branchId);
    if (p.status != null && p.status !== '') params['status'] = p.status;
    if (p.from != null && p.from !== '') params['from'] = p.from;
    if (p.to != null && p.to !== '') params['to'] = p.to;
    if (p.minOutstanding != null) params['minOutstanding'] = String(p.minOutstanding);
    if (p.maxOutstanding != null) params['maxOutstanding'] = String(p.maxOutstanding);
    if (p.ltvMin != null) params['ltvMin'] = String(p.ltvMin);
    if (p.ltvMax != null) params['ltvMax'] = String(p.ltvMax);
    if (p.page != null) params['page'] = String(p.page);
    if (p.size != null) params['size'] = String(p.size);
    if (p.sort != null && p.sort !== '') params['sort'] = p.sort;
    return this.api.get<PageResponse<BankLoanListItem>>('/bank/get-loan-data', params);
  }

  /** GET /bank/get-loan-id?loan_id= */
  getLoanById(loanId: number): Observable<LoanDetailsDto> {
    return this.api.get<LoanDetailsDto>('/bank/get-loan-id', { loan_id: String(loanId) });
  }

  /** GET /bank/get-account-statement-id?loan_id=&page=&size= */
  getAccountStatement(loanId: number, page = 0, size = 20): Observable<PageResponse<TransactionEntryDto>> {
    return this.api.get<PageResponse<TransactionEntryDto>>('/bank/get-account-statement-id', {
      loan_id: String(loanId),
      page: String(page),
      size: String(size),
    });
  }

  /** GET /bank/get-auction-elligible-collaterals - collateral eligible for auction */
  getAuctionEligibleCollaterals(page = 0, size = 20): Observable<PageResponse<CollateralListItem>> {
    return this.api.get<PageResponse<CollateralListItem>>('/bank/get-auction-elligible-collaterals', {
      page: String(page),
      size: String(size),
    });
  }

  /** GET /bank/get-auction-data - list auctions with optional filters */
  getAuctions(params: AuctionFilterParams): Observable<PageResponse<AuctionListItem>> {
    const p = params ?? {};
    const q: Record<string, string> = {};
    if (p.status != null && p.status !== '') q['status'] = p.status;
    if (p.from != null && p.from !== '') q['from'] = p.from;
    if (p.to != null && p.to !== '') q['to'] = p.to;
    if (p.page != null) q['page'] = String(p.page);
    if (p.size != null) q['size'] = String(p.size);
    return this.api.get<PageResponse<AuctionListItem>>('/bank/get-auction-data', Object.keys(q).length ? q : { page: '0', size: '100' });
  }

  /** GET /bank/get-auction-id - single auction details */
  getAuctionById(auctionId: number): Observable<AuctionListItem> {
    return this.api.get<AuctionListItem>('/bank/get-auction-id', { auction_id: String(auctionId) });
  }

  /** POST /bank/schedule-new-auctions (AuctionController) */
  scheduleAuction(body: ScheduleAuctionRequest): Observable<number> {
    return this.api.post<number>('/bank/schedule-new-auctions', body);
  }
}
