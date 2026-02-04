import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of, throwError, from } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { ApiResponse } from '../models';

@Injectable({
  providedIn: 'root',
})
export class ApiService {
  private readonly baseUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  get<T>(path: string, params?: HttpParams | { [key: string]: string | number | boolean }): Observable<T> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.get<ApiResponse<T>>(url, { params, withCredentials: true }).pipe(
      switchMap((res) => this.unwrap(res))
    );
  }

  /** GET with JSON body (e.g. /cust/get-account-statement-id). Some backends use GET + body. */
  getWithBody<T>(path: string, body: unknown): Observable<T> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.request<ApiResponse<T>>('GET', url, { body, withCredentials: true }).pipe(
      switchMap((res) => this.unwrap(res))
    );
  }

  /** GET as blob (e.g. file download). On 4xx/5xx throws with server message if body is JSON. */
  getBlob(path: string): Observable<Blob> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.get(url, { responseType: 'blob', withCredentials: true, observe: 'response' }).pipe(
      switchMap((response) => {
        if (response.ok && response.body) return of(response.body);
        const body = response.body;
        const status = response.status;
        if (body && body.type?.includes('application/json')) {
          return from(body.text()).pipe(
            switchMap((text) => {
              try {
                const err = JSON.parse(text);
                const msg = err?.error?.message || err?.message || `Request failed (${status})`;
                return throwError(() => ({ code: err?.error?.code || 'ERROR', message: msg }));
              } catch {
                return throwError(() => ({ code: 'ERROR', message: `Request failed (${status})` }));
              }
            })
          );
        }
        return throwError(() => ({
          code: 'ERROR',
          message: status === 404 ? 'File not found. Ensure the backend is running (e.g. port 8080) and the document exists.' : `Request failed (${status})`,
        }));
      })
    );
  }

  post<T>(path: string, body: unknown, params?: HttpParams | { [key: string]: string | number | boolean }): Observable<T> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.post<ApiResponse<T>>(url, body, { params, withCredentials: true }).pipe(
      switchMap((res) => this.unwrap(res))
    );
  }

  /** POST multipart/form-data. Leave Content-Type unset so the browser sets multipart/form-data with boundary. */
  postMultipart<T>(path: string, formData: FormData): Observable<T> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.post<ApiResponse<T>>(url, formData, {
      withCredentials: true,
      // Do not set Content-Type – browser must set multipart/form-data; boundary=...
    }).pipe(
      switchMap((res) => this.unwrap(res))
    );
  }

  put<T>(path: string, body: unknown): Observable<T> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    return this.http.put<ApiResponse<T>>(url, body, { withCredentials: true }).pipe(
      switchMap((res) => this.unwrap(res))
    );
  }

  private unwrap<T>(res: ApiResponse<T>): Observable<T> {
    if (res.success) {
      // Allow null data so callers can handle it; avoids spinning when backend returns success with null
      return of((res.data !== undefined ? res.data : null) as T);
    }
    if (res.error) {
      return throwError(() => ({ code: res.error!.code, message: res.error!.message }));
    }
    return throwError(() => ({ code: 'UNKNOWN', message: 'Unexpected response' }));
  }
}
