import { Injectable } from '@angular/core';
import { ErrorHandlerService } from './error-handler.service';

@Injectable({
  providedIn: 'root',
})
export class ToastService {
  constructor(private errorHandler: ErrorHandlerService) {}

  show(type: 'success' | 'error' | 'warning' | 'info', message: string): void {
    if (type === 'success') this.errorHandler.showSuccess(message);
    else if (type === 'warning') this.errorHandler.showWarning(message);
    else if (type === 'info') this.errorHandler.showInfo(message);
    else this.errorHandler.showError(message);
  }
}
