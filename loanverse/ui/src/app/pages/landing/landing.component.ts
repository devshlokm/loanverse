import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  template: `
    <div class="landing">
      <section class="container py-5 animate-slide-up">
        <div class="row align-items-center">
          <div class="col-lg-7">
            <h1 class="display-6 fw-semibold mb-3">End-to-end loan lifecycle management</h1>
            <p class="lead text-muted mb-4">
              Loanverse helps you manage the full journey: from onboarding and processing to monitoring and auctioning—all in one place.
            </p>
            <ul class="list-unstyled mb-4 landing-features">
              <li class="mb-2 d-flex align-items-center gap-2">
                <lucide-icon name="circle-check" [size]="20" class="landing-check"></lucide-icon>
                Loan onboarding with KYC and validations
              </li>
              <li class="mb-2 d-flex align-items-center gap-2">
                <lucide-icon name="circle-check" [size]="20" class="landing-check"></lucide-icon>
                Processing, review, and disbursement
              </li>
              <li class="mb-2 d-flex align-items-center gap-2">
                <lucide-icon name="circle-check" [size]="20" class="landing-check"></lucide-icon>
                Monitoring and repayment tracking
              </li>
              <li class="mb-2 d-flex align-items-center gap-2">
                <lucide-icon name="circle-check" [size]="20" class="landing-check"></lucide-icon>
                Collateral auctioning when needed
              </li>
            </ul>
            <a routerLink="/cust/register" class="btn btn-primary btn-lg">Get started — Register</a>
          </div>
          <div class="col-lg-5 mt-4 mt-lg-0">
            <div class="glass-card p-4 p-lg-5">
              <h3 class="h5 mb-3">Why Loanverse?</h3>
              <p class="small text-muted mb-0">
                A single platform for customers to apply and track loans, and for bank staff to process applications, manage tasks, and run auctions—with clear workflows and role-based access.
              </p>
            </div>
          </div>
        </div>
      </section>

      <section class="container py-4 pb-5">
        <div class="row g-4 stagger-children">
          <div class="col-md-6 col-lg-3">
            <div class="glass-panel h-100 p-4 landing-panel">
              <lucide-icon name="file-check" [size]="28" class="landing-panel-icon mb-2"></lucide-icon>
              <h4 class="h6 mb-2">Onboarding</h4>
              <p class="small text-muted mb-0">Apply with profile, income, and collateral details. Configurable validations per loan type.</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-panel h-100 p-4 landing-panel">
              <lucide-icon name="clipboard-list" [size]="28" class="landing-panel-icon mb-2"></lucide-icon>
              <h4 class="h6 mb-2">Processing</h4>
              <p class="small text-muted mb-0">Loan officer and branch manager review, field tasks, and KFS generation.</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-panel h-100 p-4 landing-panel">
              <lucide-icon name="bar-chart-3" [size]="28" class="landing-panel-icon mb-2"></lucide-icon>
              <h4 class="h6 mb-2">Monitoring</h4>
              <p class="small text-muted mb-0">Track loans, repayments, statements, and repayment health.</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-panel h-100 p-4 landing-panel">
              <lucide-icon name="gavel" [size]="28" class="landing-panel-icon mb-2"></lucide-icon>
              <h4 class="h6 mb-2">Auctioning</h4>
              <p class="small text-muted mb-0">Schedule and run auctions on eligible collaterals with bid management.</p>
            </div>
          </div>
        </div>
      </section>
    </div>
  `,
  styles: [
    `
      .landing { background: var(--color-bg); }
      .landing-check { color: var(--color-primary-600); flex-shrink: 0; }
      [data-theme='dark'] .landing-check { color: var(--color-primary-400); }
      .landing-panel { transition: transform var(--duration-fast) var(--ease-out), box-shadow var(--duration-fast) var(--ease-out); }
      .landing-panel:hover { transform: translateY(-2px); box-shadow: var(--glass-shadow); }
      .landing-panel-icon { color: var(--color-primary-500); }
      [data-theme='dark'] .landing-panel-icon { color: var(--color-primary-400); }
    `,
  ],
})
export class LandingComponent {}
