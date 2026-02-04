import { Component } from '@angular/core';
import { LoadingService } from '../../services/loading.service';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-global-spinner',
  standalone: true,
  imports: [NgIf],
  template: `
    @if (loading.isLoading()) {
      <div class="global-spinner-overlay">
        <div class="spinner-border text-primary" role="status">
          <span class="visually-hidden">Loading...</span>
        </div>
      </div>
    }
  `,
  styles: [`
    .global-spinner-overlay {
      position: fixed;
      inset: 0;
      background: var(--overlay-bg, var(--color-bg));
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 9999;
    }
    .spinner-border {
      width: 3rem;
      height: 3rem;
      color: var(--color-primary-500);
    }
    [data-theme='dark'] .global-spinner-overlay .spinner-border {
      color: var(--color-primary-400);
    }
  `],
})
export class GlobalSpinnerComponent {
  constructor(public loading: LoadingService) {}
}
