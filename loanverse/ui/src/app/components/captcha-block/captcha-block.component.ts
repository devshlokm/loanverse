import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgIf } from '@angular/common';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-captcha-block',
  standalone: true,
  imports: [FormsModule, NgIf, LucideAngularModule],
  template: `
    <div class="captcha-block">
      <label class="form-label required">Captcha</label>
      @if (loading()) {
        <div class="skeleton rounded" style="height: 60px; width: 100%;"></div>
      } @else if (imageBase64()) {
        <div class="d-flex align-items-center gap-2 flex-wrap">
          <img
            [src]="'data:image/png;base64,' + imageBase64()"
            alt="Captcha"
            class="captcha-img rounded"
          />
          <button
            type="button"
            class="btn btn-outline-secondary btn-sm captcha-refresh"
            (click)="refresh.emit()"
            title="Refresh captcha"
            aria-label="Refresh captcha"
          >
            <lucide-icon name="refresh-cw" [size]="18"></lucide-icon>
            Refresh
          </button>
        </div>
        <input
          type="text"
          class="form-control mt-2"
          [value]="captchaValue()"
          (input)="onInput($event)"
          placeholder="Enter captcha"
          maxlength="6"
          autocomplete="off"
        />
      }
    </div>
  `,
  styles: [
    `
      .captcha-img {
        max-height: 52px;
        display: block;
        border-radius: var(--radius-md);
      }
      .captcha-refresh {
        display: inline-flex;
        align-items: center;
        gap: var(--space-1);
      }
    `,
  ],
})
export class CaptchaBlockComponent {
  imageBase64 = input<string | null>(null);
  loading = input<boolean>(false);
  captchaValue = input<string>('');
  captchaValueChange = output<string>();
  refresh = output<void>();

  onInput(e: Event): void {
    this.captchaValueChange.emit((e.target as HTMLInputElement).value);
  }
}
