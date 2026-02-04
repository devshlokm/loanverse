import { Component, inject, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  template: `
    <footer class="app-footer">
      <div class="container py-4">
        <div class="row align-items-center justify-content-between">
          <div class="col-auto">
            <span class="text-muted small d-flex align-items-center gap-1">
              <lucide-icon name="landmark" [size]="16"></lucide-icon>
              Loanverse — Loan lifecycle management
            </span>
          </div>
          <div class="col-auto d-flex gap-3">
           
          </div>
        </div>
      </div>
    </footer>
  `,
  styles: [`
    .app-footer {
      border-top: 1px solid var(--color-border);
      background: var(--color-bg);
      margin-top: auto;
     
    }
    .footer-link {
      color: var(--color-text-muted);
      font-size: var(--font-size-sm);
      text-decoration: none;
      transition: color var(--duration-fast) var(--ease-out);
    }
    .footer-link:hover { color: var(--color-primary-600); }
    [data-theme='dark'] .footer-link:hover { color: var(--color-primary-400); }
  `],
})
export class FooterComponent {
  private auth = inject(AuthService);
  role = computed(() => this.auth.currentRole());

  isPublic(): boolean {
    return !this.auth.isAuthenticated();
  }

  isCustomer(): boolean {
    return this.role() === 'customer';
  }

  isBank(): boolean {
    const r = this.role();
    return r === 'admin' || r === 'management' || r === 'loan_officer' || r === 'field_officer';
  }
}
