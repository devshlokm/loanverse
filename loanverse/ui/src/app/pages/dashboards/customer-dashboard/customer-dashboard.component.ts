// import { Component, inject, OnInit, signal } from '@angular/core';
// import { DecimalPipe } from '@angular/common';
// import { RouterLink } from '@angular/router';
// import { CustomerService } from '../../../services/customer.service';
// import {
//   LatestStateResponse,
//   LoanApplicationSummary,
//   LoanSummary,
// } from '../../../models/customer.model';
// import { LucideAngularModule } from 'lucide-angular';

// @Component({
//   selector: 'app-customer-dashboard',
//   standalone: true,
//   imports: [RouterLink, LucideAngularModule, DecimalPipe],
//   template: `
//     <div class="container py-4 animate-slide-up">
//       <h2 class="mb-4 fw-semibold">Dashboard</h2>

//       <!-- Apply for loan cards -->
//       <section class="mb-4">
//         <h3 class="h5 mb-3 fw-semibold">Apply for a loan</h3>
//         <div class="row g-3">
//           <div class="col-md-4">
//             <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'auto_loan' }" class="text-decoration-none">
//               <div class="glass-card h-100 p-4 cust-loan-card">
//                 <lucide-icon name="car" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
//                 <h4 class="h6 mb-1">Apply for Auto Loan</h4>
//                 <p class="small text-muted mb-0">Finance your vehicle with competitive rates.</p>
//               </div>
//             </a>
//           </div>
//           <div class="col-md-4">
//             <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'home_loan' }" class="text-decoration-none">
//               <div class="glass-card h-100 p-4 cust-loan-card">
//                 <lucide-icon name="house" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
//                 <h4 class="h6 mb-1">Apply for Home Loan</h4>
//                 <p class="small text-muted mb-0">Buy or build your dream home.</p>
//               </div>
//             </a>
//           </div>
//           <div class="col-md-4">
//             <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'personal_loan_no_collateral' }" class="text-decoration-none">
//               <div class="glass-card h-100 p-4 cust-loan-card">
//                 <lucide-icon name="wallet" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
//                 <h4 class="h6 mb-1">Apply for Personal Loan</h4>
//                 <p class="small text-muted mb-0">Unsecured personal loan for your needs.</p>
//               </div>
//             </a>
//           </div>
//         </div>
//       </section>

//       <!-- Continue incomplete application card -->
//       @if (incomplete(); as inc) {
//         <div class="glass-card mb-4 cust-continue-card">
//           <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
//             <div class="d-flex align-items-center gap-3">
//               <div class="cust-continue-icon rounded-circle d-flex align-items-center justify-content-center">
//                 <lucide-icon name="file-edit" [size]="24"></lucide-icon>
//               </div>
//               <div>
//                 <h3 class="h5 mb-1">Continue your application</h3>
//                 <p class="text-muted small mb-0">You have an incomplete loan application. Pick up where you left off.</p>
//               </div>
//             </div>
//             <a [routerLink]="['/cust/applications/new']" [queryParams]="{ id: inc.loanApplicationId }" class="btn btn-primary">
//               Continue
//             </a>
//           </div>
//         </div>
//       } @else if (incompleteError()) {
//         <div class="alert alert-info mb-4" role="alert">
//           No incomplete application. You can start a new one from Applications.
//         </div>
//       }

//       <!-- Loan applications section -->
//       <section class="mb-4">
//         <h3 class="h5 mb-3 fw-semibold">Loan applications</h3>
//         @if (applicationsLoading()) {
//           <div class="glass-card py-5 text-center text-muted">
//             <span class="spinner-border spinner-border-sm me-2" role="status"></span>
//             Loading applications…
//           </div>
//         } @else if (applications().length === 0) {
//           <div class="glass-card py-4 text-center text-muted">
//             No loan applications yet.
//           </div>
//         } @else {
//           <div class="row g-3">
//             @for (app of applications(); track app.loanApplicationId) {
//               <div class="col-md-6 col-lg-4">
//                 <a [routerLink]="['/cust/application', app.loanApplicationId]" class="text-decoration-none text-body">
//                   <div class="glass-card h-100 cust-card-hover">
//                     <div class="d-flex justify-content-between align-items-start mb-2">
//                       <span class="badge bg-secondary">{{ app.status }}</span>
//                       <lucide-icon name="chevron-right" [size]="18" class="text-muted"></lucide-icon>
//                     </div>
//                     <h4 class="h6 mb-1">Application #{{ app.loanApplicationId }}</h4>
//                     @if (app.loanType) {
//                       <p class="small text-muted mb-1">{{ formatLoanType(app.loanType) }}</p>
//                     }
//                     @if (app.loanAmount != null && app.loanAmount > 0) {
//                       <p class="small mb-0">Amount: {{ app.loanAmount | number:'1.2-2' }}</p>
//                     }
//                   </div>
//                 </a>
//               </div>
//             }
//           </div>
//         }
//       </section>

//       <!-- Running loans section -->
//       <section class="mb-4">
//         <h3 class="h5 mb-3 fw-semibold">Running loans</h3>
//         @if (loansLoading()) {
//           <div class="glass-card py-5 text-center text-muted">
//             <span class="spinner-border spinner-border-sm me-2" role="status"></span>
//             Loading loans…
//           </div>
//         } @else if (loans().length === 0) {
//           <div class="glass-card py-4 text-center text-muted">
//             No active loans.
//           </div>
//         } @else {
//           <div class="row g-3">
//             @for (loan of loans(); track loan.loanId) {
//               <div class="col-md-6 col-lg-4">
//                 <a [routerLink]="['/cust/loan', loan.loanId]" class="text-decoration-none text-body">
//                   <div class="glass-card h-100 cust-card-hover">
//                     <div class="d-flex justify-content-between align-items-start mb-2">
//                       <span class="badge bg-success">{{ loan.status }}</span>
//                       <lucide-icon name="chevron-right" [size]="18" class="text-muted"></lucide-icon>
//                     </div>
//                     <h4 class="h6 mb-1">Loan #{{ loan.loanId }}</h4>
//                     <p class="small text-muted mb-1">Outstanding: {{ loan.totalOutstanding | number:'1.2-2' }}</p>
//                     <p class="small mb-0">Limit: {{ loan.totalLimit | number:'1.2-2' }}</p>
//                   </div>
//                 </a>
//               </div>
//             }
//           </div>
//         }
//       </section>

//       <!-- Everything: Auctions Dashboard -->
//       <section>
//         <h3 class="h5 mb-3 fw-semibold">Everything</h3>
//         <div class="row g-3">
//           <div class="col-md-4">
//             <a [routerLink]="['/cust/auctions']" class="text-decoration-none">
//               <div class="glass-card h-100 p-4 cust-loan-card">
//                 <lucide-icon name="gavel" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
//                 <h4 class="h6 mb-1">Auctions Dashboard</h4>
//                 <p class="small text-muted mb-0">Browse open auctions, apply to participate, and place bids.</p>
//               </div>
//             </a>
//           </div>
//         </div>
//       </section>
//     </div>
//   `,
//   styles: [`
//     .cust-continue-card { border-left: 4px solid var(--color-primary-500, #0d9488); }
//     .cust-continue-icon {
//       width: 48px;
//       height: 48px;
//       background: var(--color-primary-100, rgba(13, 148, 136, 0.15));
//       color: var(--color-primary-600, #0d9488);
//     }
//     [data-theme='dark'] .cust-continue-icon {
//       background: rgba(45, 212, 191, 0.2);
//       color: var(--color-primary-400);
//     }
//     .cust-card-hover:hover { transform: translateY(-2px); }
//     .cust-loan-card {
//       transition: transform var(--duration-fast) var(--ease-out), box-shadow var(--duration-fast) var(--ease-out);
//       color: var(--color-text);
//     }
//     .cust-loan-card:hover {
//       transform: translateY(-2px);
//       box-shadow: var(--glass-shadow);
//     }
//     .cust-loan-icon { color: var(--color-primary-500); }
//     [data-theme='dark'] .cust-loan-icon { color: var(--color-primary-400); }
//   `],
// })
// export class CustomerDashboardComponent implements OnInit {
//   private customer = inject(CustomerService);

//   incomplete = signal<LatestStateResponse | null>(null);
//   incompleteError = signal(false);
//   applications = signal<LoanApplicationSummary[]>([]);
//   applicationsLoading = signal(true);
//   loans = signal<LoanSummary[]>([]);
//   loansLoading = signal(true);

//   ngOnInit(): void {
//     this.loadLatestIncomplete();
//     this.loadApplications();
//     this.loadLoans();
//   }

//   private loadLatestIncomplete(): void {
//     this.customer.getLatestIncompleteApplication().subscribe({
//       next: (res) => this.incomplete.set(res),
//       error: () => this.incompleteError.set(true),
//     });
//   }

//   private loadApplications(): void {
//     this.applicationsLoading.set(true);
//     this.customer.getLoanApplications({ page: 0, size: 10 }).subscribe({
//       next: (page) => {
//         this.applications.set(page.content ?? []);
//         this.applicationsLoading.set(false);
//       },
//       error: () => {
//         this.applications.set([]);
//         this.applicationsLoading.set(false);
//       },
//     });
//   }

//   private loadLoans(): void {
//     this.loansLoading.set(true);
//     this.customer.getLoans({ page: 0, size: 10 }).subscribe({
//       next: (page) => {
//         this.loans.set(page.content ?? []);
//         this.loansLoading.set(false);
//       },
//       error: () => {
//         this.loans.set([]);
//         this.loansLoading.set(false);
//       },
//     });
//   }

//   formatLoanType(type: string): string {
//     return type.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
//   }
// }




import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../../services/customer.service';
import {
  LatestStateResponse,
  LoanApplicationSummary,
  LoanSummary,
} from '../../../models/customer.model';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-customer-dashboard',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, DecimalPipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <h2 class="mb-4 fw-semibold">Dashboard</h2>

      <!-- Apply for loan cards -->
      <section class="mb-4">
        <h3 class="h5 mb-3 fw-semibold">Apply for a loan</h3>
        <div class="row g-3">
          <div class="col-md-4">
            <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'auto_loan' }" class="text-decoration-none">
              <div class="glass-card h-100 p-4 cust-loan-card">
                <lucide-icon name="car" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
                <h4 class="h6 mb-1">Apply for Auto Loan</h4>
                <p class="small text-muted mb-0">Finance your vehicle with competitive rates.</p>
              </div>
            </a>
          </div>
          <div class="col-md-4">
            <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'home_loan' }" class="text-decoration-none">
              <div class="glass-card h-100 p-4 cust-loan-card">
                <lucide-icon name="house" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
                <h4 class="h6 mb-1">Apply for Home Loan</h4>
                <p class="small text-muted mb-0">Buy or build your dream home.</p>
              </div>
            </a>
          </div>
          <div class="col-md-4">
            <a [routerLink]="['/cust/applications/new']" [queryParams]="{ type: 'personal_loan_no_collateral' }" class="text-decoration-none">
              <div class="glass-card h-100 p-4 cust-loan-card">
                <lucide-icon name="wallet" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
                <h4 class="h6 mb-1">Apply for Personal Loan</h4>
                <p class="small text-muted mb-0">Unsecured personal loan for your needs.</p>
              </div>
            </a>
          </div>
        </div>
      </section>

      <!-- Continue incomplete application card -->
      @if (incomplete(); as inc) {
        <div class="glass-card mb-4 cust-continue-card">
          <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
            <div class="d-flex align-items-center gap-3">
              <div class="cust-continue-icon rounded-circle d-flex align-items-center justify-content-center">
                <lucide-icon name="file-edit" [size]="24"></lucide-icon>
              </div>
              <div>
                <h3 class="h5 mb-1">Continue your application</h3>
                <p class="text-muted small mb-0">You have an incomplete loan application. Pick up where you left off.</p>
              </div>
            </div>
            <a [routerLink]="['/cust/applications/new']" [queryParams]="{ id: inc.loanApplicationId }" class="btn btn-primary">
              Continue
            </a>
          </div>
        </div>
      } @else if (incompleteError()) {
        <div class="alert alert-info mb-4" role="alert">
          No incomplete application. You can start a new one from Applications.
        </div>
      }

      <!-- Loan applications section -->
      <section class="mb-4">
        <h3 class="h5 mb-3 fw-semibold">Loan applications</h3>
        @if (applicationsLoading()) {
          <div class="glass-card py-5 text-center text-muted">
            <span class="spinner-border spinner-border-sm me-2" role="status"></span>
            Loading applications…
          </div>
        } @else if (applications().length === 0) {
          <div class="glass-card py-4 text-center text-muted">
            No loan applications yet.
          </div>
        } @else {
          <div class="row g-3">
            @for (app of applications(); track app.loanApplicationId) {
              <div class="col-md-6 col-lg-4">
                <a [routerLink]="['/cust/application', app.loanApplicationId]" class="text-decoration-none text-body">
                  <div class="glass-card h-100 cust-card-hover">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                      <span class="badge bg-secondary">{{ formatSnake(app.status) }}</span>
                      <lucide-icon name="chevron-right" [size]="18" class="text-muted"></lucide-icon>
                    </div>
                    <h4 class="h6 mb-1">Application #{{ app.loanApplicationId }}</h4>
                    @if (app.loanType) {
                      <p class="small text-muted mb-1">{{ formatSnake(app.loanType) }}</p>
                    }
                    @if (app.loanAmount != null && app.loanAmount > 0) {
                      <p class="small mb-0">Amount: {{ app.loanAmount | number:'1.2-2' }}</p>
                    }
                  </div>
                </a>
              </div>
            }
          </div>
        }
      </section>

      <!-- Running loans section -->
      <section class="mb-4">
        <h3 class="h5 mb-3 fw-semibold">Running loans</h3>
        @if (loansLoading()) {
          <div class="glass-card py-5 text-center text-muted">
            <span class="spinner-border spinner-border-sm me-2" role="status"></span>
            Loading loans…
          </div>
        } @else if (loans().length === 0) {
          <div class="glass-card py-4 text-center text-muted">
            No active loans.
          </div>
        } @else {
          <div class="row g-3">
            @for (loan of loans(); track loan.loanId) {
              <div class="col-md-6 col-lg-4">
                <a [routerLink]="['/cust/loan', loan.loanId]" class="text-decoration-none text-body">
                  <div class="glass-card h-100 cust-card-hover">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                      <span class="badge bg-success">{{ formatSnake(loan.status) }}</span>
                      <lucide-icon name="chevron-right" [size]="18" class="text-muted"></lucide-icon>
                    </div>
                    <h4 class="h6 mb-1">Loan #{{ loan.loanId }}</h4>
                    <p class="small text-muted mb-1">Outstanding: {{ loan.totalOutstanding | number:'1.2-2' }}</p>
                    <p class="small mb-0">Limit: {{ loan.totalLimit | number:'1.2-2' }}</p>
                  </div>
                </a>
              </div>
            }
          </div>
        }
      </section>

      <!-- Everything: Auctions Dashboard -->
      <section>
        <h3 class="h5 mb-3 fw-semibold">Everything</h3>
        <div class="row g-3">
          <div class="col-md-4">
            <a [routerLink]="['/cust/auctions']" class="text-decoration-none">
              <div class="glass-card h-100 p-4 cust-loan-card">
                <lucide-icon name="gavel" [size]="28" class="cust-loan-icon mb-2"></lucide-icon>
                <h4 class="h6 mb-1">Auctions Dashboard</h4>
                <p class="small text-muted mb-0">Browse open auctions, apply to participate, and place bids.</p>
              </div>
            </a>
          </div>
        </div>
      </section>
    </div>
  `,
  styles: [`
    .cust-continue-card { border-left: 4px solid var(--color-primary-500, #0d9488); }
    .cust-continue-icon {
      width: 48px;
      height: 48px;
      background: var(--color-primary-100, rgba(13, 148, 136, 0.15));
      color: var(--color-primary-600, #0d9488);
    }
    [data-theme='dark'] .cust-continue-icon {
      background: rgba(45, 212, 191, 0.2);
      color: var(--color-primary-400);
    }
    .cust-card-hover:hover { transform: translateY(-2px); }
    .cust-loan-card {
      transition: transform var(--duration-fast) var(--ease-out), box-shadow var(--duration-fast) var(--ease-out);
      color: var(--color-text);
    }
    .cust-loan-card:hover {
      transform: translateY(-2px);
      box-shadow: var(--glass-shadow);
    }
    .cust-loan-icon { color: var(--color-primary-500); }
    [data-theme='dark'] .cust-loan-icon { color: var(--color-primary-400); }
  `],
})
export class CustomerDashboardComponent implements OnInit {
  private customer = inject(CustomerService);

  incomplete = signal<LatestStateResponse | null>(null);
  incompleteError = signal(false);
  applications = signal<LoanApplicationSummary[]>([]);
  applicationsLoading = signal(true);
  loans = signal<LoanSummary[]>([]);
  loansLoading = signal(true);

  ngOnInit(): void {
    this.loadLatestIncomplete();
    this.loadApplications();
    this.loadLoans();
  }

  private loadLatestIncomplete(): void {
    this.customer.getLatestIncompleteApplication().subscribe({
      next: (res) => this.incomplete.set(res),
      error: () => this.incompleteError.set(true),
    });
  }

  private loadApplications(): void {
    this.applicationsLoading.set(true);
    this.customer.getLoanApplications({ page: 0, size: 10 }).subscribe({
      next: (page) => {
        this.applications.set(page.content ?? []);
        this.applicationsLoading.set(false);
      },
      error: () => {
        this.applications.set([]);
        this.applicationsLoading.set(false);
      },
    });
  }

  private loadLoans(): void {
    this.loansLoading.set(true);
    this.customer.getLoans({ page: 0, size: 10 }).subscribe({
      next: (page) => {
        this.loans.set(page.content ?? []);
        this.loansLoading.set(false);
      },
      error: () => {
        this.loans.set([]);
        this.loansLoading.set(false);
      },
    });
  }

  /**
   * Converts snake_case (e.g., "kfs_ready") to words:
   * - underscores -> spaces
   * - lowercased (default)
   * Pass `casing: 'title'` if you ever want Title Case instead.
   */
  formatSnake(value: string | null | undefined, casing: 'lower' | 'title' = 'lower'): string {
    if (!value) return '';
    const spaced = value.replace(/_/g, ' ').trim();
    if (casing === 'title') {
      return spaced.replace(/\b\w/g, (c) => c.toUpperCase());
    }
    return spaced.toLowerCase();
  }

  /** Backward helper kept for compatibility; now delegates to formatSnake (lowercase). */
  formatLoanType(type: string): string {
    return this.formatSnake(type, 'lower');
  }
}