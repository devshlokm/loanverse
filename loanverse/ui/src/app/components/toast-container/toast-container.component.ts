import { Component, inject, OnInit, OnDestroy } from '@angular/core';
import { NgFor } from '@angular/common';
import { ErrorHandlerService, ToastMessage } from '../../services/error-handler.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [NgFor],
  template: `
    <div class="toast-wrapper" aria-live="polite">
      @for (t of toasts; track t.id; let i = $index) {
        <div
          class="toast-item"
          [attr.data-type]="t.type"
          role="alert"
        >
          <span class="toast-message">{{ t.message }}</span>
          <button type="button" class="toast-dismiss" (click)="dismiss(i)" aria-label="Close">
            <span aria-hidden="true">&times;</span>
          </button>
        </div>
      }
    </div>
  `,
  styles: [`
    .toast-wrapper {
      position: fixed;
      top: 4.25rem;
      left: 50%;
      transform: translateX(-50%);
      z-index: var(--z-toast, 1080);
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
      max-width: 90vw;
      width: 360px;
      pointer-events: none;
    }
    .toast-wrapper .toast-item {
      pointer-events: auto;
      width: 100%;
      min-height: 48px;
      padding: 0.75rem 1rem;
      border-radius: var(--radius-lg);
      border: 1px solid var(--color-border);
      box-shadow: var(--glass-shadow);
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 0.75rem;
      font-size: var(--font-size-sm);
      color: var(--color-text-inverse);
      animation: toastIn 0.1s ease-out;
    }
    .toast-item[data-type="success"] {
      background: var(--color-primary-600);
      border-color: var(--color-primary-700);
    }
    [data-theme="dark"] .toast-item[data-type="success"] {
      background: var(--color-primary-500);
      border-color: var(--color-primary-600);
    }
    .toast-item[data-type="error"] {
      background: var(--color-danger, #dc3545);
      border-color: var(--color-danger);
      opacity: 0.95;
    }
    [data-theme="dark"] .toast-item[data-type="error"] {
      border-color: rgba(255, 255, 255, 0.2);
    }
    .toast-item[data-type="warning"] {
      background: var(--color-accent-500);
      border-color: var(--color-accent-600);
      color: var(--color-neutral-0);
    }
    .toast-item[data-type="info"] {
      background: var(--color-primary-600);
      border-color: var(--color-primary-700);
    }
    .toast-message { flex: 1; }
    .toast-dismiss {
      background: none;
      border: none;
      color: inherit;
      opacity: 0.9;
      cursor: pointer;
      padding: 0.25rem;
      font-size: 1.25rem;
      line-height: 1;
    }
    .toast-dismiss:hover { opacity: 1; }
    @keyframes toastIn {
      from { opacity: 0; transform: translateY(-8px); }
      to   { opacity: 1; transform: translateY(0); }
    }
  `],
})
export class ToastContainerComponent implements OnInit, OnDestroy {
  private errorHandler = inject(ErrorHandlerService);
  toasts: ToastMessage[] = [];
  private unsub: (() => void) | null = null;

  /** Default auto-dismiss (ms). Use per-toast `duration` to override. Set duration: 0 to make a toast sticky. */
  private readonly defaultAutoDismissMs = 1500;

  /** Track per-toast timeouts so we can clear them on dismiss/destroy (keyed by normalized id). */
  private timeouts = new Map<string, any>();

  ngOnInit(): void {
    // Initial load
    this.toasts = this.errorHandler.getToasts();
    this.scheduleAutoDismissForNewToasts();

    // Subscribe to toast list changes
    this.unsub = this.errorHandler.onToast(() => {
      this.toasts = this.errorHandler.getToasts();
      this.scheduleAutoDismissForNewToasts();
    });
  }

  ngOnDestroy(): void {
    this.unsub?.();
    this.clearAllTimeouts();
  }

  dismiss(index: number): void {
    const toast = this.toasts[index];
    if (toast && toast.id != null) {
      this.clearTimeoutFor(toast.id);
    }
    this.errorHandler.dismiss(index);
    this.toasts = this.errorHandler.getToasts();
  }

  // ----------------- helpers -----------------

  /** Normalize id (string/number) to string key for maps */
  private idKey(id: string | number): string {
    return String(id);
  }

  /** Schedule auto-dismiss for new toasts; respect per-toast duration if provided. */
  private scheduleAutoDismissForNewToasts(): void {
    for (const t of this.toasts) {
      if (t?.id == null) continue;

      const key = this.idKey(t.id);
      if (this.timeouts.has(key)) continue;

      // Per-toast override: if t.duration is 0, keep it sticky (no auto-dismiss)
      const ms: number = (t as any).duration ?? this.defaultAutoDismissMs;
      if (ms === 0) continue;

      const handle = setTimeout(() => {
        // Find current index; list may have changed
        const idx = this.toasts.findIndex(x => x.id === t.id);
        if (idx > -1) {
          this.dismiss(idx);
        } else {
          // If not found, clear timeout reference
          this.clearTimeoutFor(t.id as any);
        }
      }, ms);

      this.timeouts.set(key, handle);
    }

    // Hygiene: clear timeouts for any IDs no longer present
    for (const key of Array.from(this.timeouts.keys())) {
      const stillExists = this.toasts.some(t => t?.id != null && this.idKey(t.id as any) === key);
      if (!stillExists) {
        const handle = this.timeouts.get(key);
        if (handle) clearTimeout(handle);
        this.timeouts.delete(key);
      }
    }
  }

  private clearTimeoutFor(id: string | number): void {
    const key = this.idKey(id);
    const handle = this.timeouts.get(key);
    if (handle) {
      clearTimeout(handle);
      this.timeouts.delete(key);
    }
  }

  private clearAllTimeouts(): void {
    for (const handle of this.timeouts.values()) {
      clearTimeout(handle);
    }
    this.timeouts.clear();
  }
}
