import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-page-header',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  template: `
    <div class="page-header d-flex align-items-center justify-content-between gap-3 mb-4">
      <div class="d-flex align-items-center gap-2 min-w-0">
        @if (backLink()) {
          <a [routerLink]="backLink()!" class="page-header-back" [attr.aria-label]="backLabel() || 'Back'">
            <lucide-icon name="arrow-left" [size]="22"></lucide-icon>
          </a>
        }
        <h1 class="page-header-title mb-0 fw-semibold">{{ title() }}</h1>
      </div>
      @if (showClose()) {
        <button type="button" class="page-header-close" (click)="close.emit()" [attr.aria-label]="'Close'">
          <lucide-icon name="x" [size]="22"></lucide-icon>
        </button>
      }
    </div>
  `,
  styles: [`
    .page-header-title { font-size: var(--font-size-xl); color: var(--color-text); }
    .page-header-back,
    .page-header-close {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 2.25rem;
      height: 2.25rem;
      border-radius: var(--radius-lg);
      color: var(--color-text-muted);
      border: none;
      background: transparent;
      cursor: pointer;
      transition: color var(--duration-fast) var(--ease-out), background-color var(--duration-fast) var(--ease-out);
      flex-shrink: 0;
    }
    .page-header-back:hover,
    .page-header-close:hover {
      color: var(--color-text);
      background: var(--color-neutral-100);
    }
    [data-theme='dark'] .page-header-back:hover,
    [data-theme='dark'] .page-header-close:hover { background: var(--color-neutral-200); }
    .page-header-back:focus-visible,
    .page-header-close:focus-visible {
      outline: none;
      box-shadow: 0 0 0 2px var(--color-border-focus);
    }
  `],
})
export class PageHeaderComponent {
  title = input<string>('');
  backLink = input<string | null>(null);
  backLabel = input<string>('Back');
  showClose = input<boolean>(false);
  close = output<void>();
}
