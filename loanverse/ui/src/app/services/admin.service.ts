import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { ApiResponse } from '../models';
import type {
  UserSummary,
  LogItem,
  AdminPageResponse,
  GetUsersParams,
  GetLogsParams,
  GetConfigResponse,
  AddNewUserRequest,
  ModifyUserRequest,
  ArchiveUserRequest,
  UpdateConfigRequest,
} from '../models/admin.model';

@Injectable({
  providedIn: 'root',
})
export class AdminService {
  private readonly base = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  private unwrap<T>(res: ApiResponse<T>): T {
    if (res.success && res.data !== undefined) return res.data as T;
    throw res.error ?? { code: 'UNKNOWN', message: 'Unexpected response' };
  }

  getUsers(params: GetUsersParams = {}): Observable<AdminPageResponse<UserSummary>> {
    let httpParams = new HttpParams();
    if (params.page != null) httpParams = httpParams.set('page', String(params.page));
    if (params.size != null) httpParams = httpParams.set('size', String(params.size));
    const f = params.filters;
    if (f) {
      if (f.role != null) httpParams = httpParams.set('filters.role', f.role);
      if (f.status !== undefined && f.status !== null)
        httpParams = httpParams.set('filters.status', String(f.status));
      if (f.email != null) httpParams = httpParams.set('filters.email', f.email);
      if (f.phone != null) httpParams = httpParams.set('filters.phone', f.phone);
      if (f.name != null) httpParams = httpParams.set('filters.name', f.name);
    }
    return this.http
      .get<ApiResponse<AdminPageResponse<UserSummary>>>(`${this.base}/get-users`, {
        params: httpParams,
        withCredentials: true,
      })
      .pipe(map((res) => this.unwrap(res)));
  }

  getLogs(params: GetLogsParams = {}): Observable<AdminPageResponse<LogItem>> {
    let httpParams = new HttpParams();
    if (params.page != null) httpParams = httpParams.set('page', String(params.page));
    if (params.size != null) httpParams = httpParams.set('size', String(params.size));
    const f = params.filters;
    if (f) {
      if (f.userId != null) httpParams = httpParams.set('filters.userId', String(f.userId));
      if (f.from != null) httpParams = httpParams.set('filters.from', f.from);
      if (f.to != null) httpParams = httpParams.set('filters.to', f.to);
      if (f.actionLike != null) httpParams = httpParams.set('filters.actionLike', f.actionLike);
    }
    return this.http
      .get<ApiResponse<AdminPageResponse<LogItem>>>(`${this.base}/get-logs`, {
        params: httpParams,
        withCredentials: true,
      })
      .pipe(map((res) => this.unwrap(res)));
  }

  getConfig(): Observable<GetConfigResponse> {
    return this.http
      .get<ApiResponse<GetConfigResponse>>(`${this.base}/config`, {
        withCredentials: true,
      })
      .pipe(map((res) => this.unwrap(res)));
  }

  updateConfig(req: UpdateConfigRequest, etag?: string): Observable<void> {
    let headers = new HttpHeaders();
    if (etag) headers = headers.set('If-Match', etag);
    return this.http
      .put<ApiResponse<void>>(`${this.base}/config`, req, {
        withCredentials: true,
        headers,
      })
      .pipe(map((res) => this.unwrap(res)));
  }

  addNewUser(req: AddNewUserRequest): Observable<{ user_id: number }> {
    return this.http
      .post<ApiResponse<Record<string, number>>>(`${this.base}/add-new-user`, req, {
        withCredentials: true,
      })
      .pipe(map((res) => this.unwrap(res) as { user_id: number }));
  }

  modifyUser(req: ModifyUserRequest): Observable<void> {
    return this.http
      .put<ApiResponse<void>>(`${this.base}/modify-user`, req, { withCredentials: true })
      .pipe(map((res) => this.unwrap(res)));
  }

  archiveUser(req: ArchiveUserRequest): Observable<void> {
    return this.http
      .post<ApiResponse<void>>(`${this.base}/archive-user`, req, { withCredentials: true })
      .pipe(map((res) => this.unwrap(res)));
  }
}
