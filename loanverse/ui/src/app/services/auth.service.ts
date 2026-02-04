import { Injectable, signal, computed } from '@angular/core';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { ApiService } from './api.service';
import {
  JwtLoginResponse,
  CurrentUser,
  UserRole,
  RegisterSendOtpRequest,
  RegisterVerifyOtpRequest,
  ForgotPwdVerifyOtpRequest,
} from '../models';

const TOKEN_KEY = 'loanverse_token';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private tokenSignal = signal<string | null>(this.getStoredToken());
  private roleSignal = signal<UserRole | null>(this.getStoredRole());

  readonly token = this.tokenSignal.asReadonly();
  readonly currentRole = this.roleSignal.asReadonly();
  readonly currentUser = computed<CurrentUser | null>(() => {
    const t = this.tokenSignal();
    const r = this.roleSignal();
    if (!t || !r) return null;
    const userId = this.parseUserIdFromToken(t);
    return userId != null ? { userId, role: r } : null;
  });
  readonly isAuthenticated = computed(() => !!this.tokenSignal());

  constructor(
    private api: ApiService,
    private router: Router
  ) {}

  getToken(): string | null {
    return this.tokenSignal();
  }

  /** Redirect to role-specific dashboard after login */
  redirectAfterLogin(): void {
    const role = this.roleSignal();
    if (role === 'customer') this.router.navigate(['/cust/dashboard']);
    else if (role === 'admin') this.router.navigate(['/admin/dashboard']);
    else if (role === 'loan_officer' || role === 'field_officer') this.router.navigate(['/bank/tasks']);
    else if (role) this.router.navigate(['/bank/dashboard']);
    else this.router.navigate(['/']);
  }

  registerSendOtp(body: RegisterSendOtpRequest): Observable<void> {
    return this.api.post<void>('/cust/register/send-otp', body);
  }

  registerVerifyOtp(body: RegisterVerifyOtpRequest): Observable<void> {
    return this.api.post<void>('/cust/register/verify-otp', body);
  }

  loginCustomerSendOtp(username: string, password: string, captchaValue: string): Observable<void> {
    return this.api.post<void>('/cust/sign-in/send-otp', {
      username,
      password,
      captchaValue,
    });
  }

  loginCustomerVerifyOtp(
    username: string,
    password: string,
    otp: string,
    captchaValue: string
  ): Observable<JwtLoginResponse> {
    return this.api
      .post<JwtLoginResponse>('/cust/sign-in/verify-otp', {
        username,
        password,
        otp,
        captchaValue,
      })
      .pipe(tap((res) => this.setSession(res)));
  }

  loginBankSendOtp(username: string, password: string, captchaValue: string): Observable<void> {
    return this.api.post<void>('/bank/sign-in-send-otp', {
      username,
      password,
      captchaValue,
    });
  }

  loginBankVerifyOtp(
    username: string,
    password: string,
    otp: string,
    captchaValue: string
  ): Observable<JwtLoginResponse> {
    return this.api
      .post<JwtLoginResponse>('/bank/sign-in-verify-otp', {
        username,
        password,
        otp,
        captchaValue,
      })
      .pipe(tap((res) => this.setSession(res)));
  }

  forgotPasswordSendOtp(username: string, captchaValue: string): Observable<void> {
    return this.api.post<void>('/cust/forget-password-send-otp', {
      username,
      captchaValue,
    });
  }

  forgotPasswordVerifyOtp(body: ForgotPwdVerifyOtpRequest): Observable<void> {
    return this.api.post<void>('/cust/forget-password-verify-otp', body);
  }

  bankResetPassword(newPassword: string): Observable<void> {
    return this.api.post<void>('/bank/reset-password', { newPassword });
  }

  logout(): void {
    this.tokenSignal.set(null);
    this.roleSignal.set(null);
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(TOKEN_KEY + '_role');
    this.router.navigate(['/']);
  }

  setSession(login: JwtLoginResponse): void {
    this.tokenSignal.set(login.token);
    const role = login.role as UserRole;
    this.roleSignal.set(role);
    sessionStorage.setItem(TOKEN_KEY, login.token);
    sessionStorage.setItem(TOKEN_KEY + '_role', login.role);
  }

  private getStoredToken(): string | null {
    return sessionStorage.getItem(TOKEN_KEY);
  }

  private getStoredRole(): UserRole | null {
    const r = sessionStorage.getItem(TOKEN_KEY + '_role');
    return r as UserRole | null;
  }

  private parseUserIdFromToken(token: string): number | null {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const sub = payload.sub;
      return typeof sub === 'number' ? sub : parseInt(sub, 10);
    } catch {
      return null;
    }
  }
}
