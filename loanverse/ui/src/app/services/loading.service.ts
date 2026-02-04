import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LoadingService {
  private readonly loadingSignal = signal(0);

  readonly isLoading = this.loadingSignal.asReadonly();

  show(): void {
    this.loadingSignal.update((c) => c + 1);
  }

  hide(): void {
    this.loadingSignal.update((c) => Math.max(0, c - 1));
  }
}
