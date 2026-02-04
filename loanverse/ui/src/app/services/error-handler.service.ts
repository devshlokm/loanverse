import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from './auth.service';

export interface ToastMessage {
  id?: number;
  type: 'error' | 'warning' | 'info' | 'success';
  message: string;
  code?: string;
}

@Injectable({
  providedIn: 'root',
})
export class ErrorHandlerService {
  private toasts: ToastMessage[] = [];
  private listeners: ((msg: ToastMessage) => void)[] = [];
  private nextId = 0;

  constructor(
    private router: Router,
    private auth: AuthService
  ) {}

  handle(error: unknown): void {
    const msg = this.toMessage(error);
    msg.id = ++this.nextId;
    this.toasts.push(msg);
    this.listeners.forEach((fn) => fn(msg));
    if (msg.code === 'UNAUTHORIZED' || (error instanceof HttpErrorResponse && error.status === 401)) {
      this.auth.logout();
      this.router.navigate(['/']);
      return;
    }
    if (msg.code === 'RESET_PASSWORD_REQUIRED') {
      this.router.navigate(['/bank/reset-password']);
    }
  }

  showSuccess(message: string): void {
    this.pushToast('success', message);
  }

  showWarning(message: string): void {
    this.pushToast('warning', message);
  }

  showInfo(message: string): void {
    this.pushToast('info', message);
  }

  showError(message: string): void {
    this.pushToast('error', message);
  }

  private pushToast(type: ToastMessage['type'], message: string): void {
    const msg: ToastMessage = { id: ++this.nextId, type, message };
    this.toasts.push(msg);
    this.listeners.forEach((fn) => fn(msg));
  }

  onToast(fn: (msg: ToastMessage) => void): () => void {
    this.listeners.push(fn);
    return () => {
      this.listeners = this.listeners.filter((l) => l !== fn);
    };
  }

  getToasts(): ToastMessage[] {
    return [...this.toasts];
  }

  dismiss(index: number): void {
    this.toasts.splice(index, 1);
  }

  private toMessage(error: unknown): ToastMessage {
    if (error && typeof error === 'object' && 'code' in error && 'message' in error) {
      return {
        type: 'error',
        message: (error as { message: string }).message,
        code: (error as { code: string }).code,
      };
    }
    if (error instanceof HttpErrorResponse) {
      const body = error.error;
      if (body?.error?.message) {
        return { type: 'error', message: body.error.message, code: body.error.code };
      }
      return {
        type: 'error',
        message: error.message || 'Request failed',
        code: String(error.status),
      };
    }
    return {
      type: 'error',
      message: error instanceof Error ? error.message : 'An error occurred',
    };
  }
}
