// import {
//   Component,
//   inject,
//   OnInit,
//   signal,
//   computed,
// } from '@angular/core';
// import { ActivatedRoute, RouterLink } from '@angular/router';
// import { DatePipe, DecimalPipe } from '@angular/common';
// import { CustomerService } from '../../services/customer.service';
// import {
//   LoanApplicationStatus,
//   KfsDto,
// } from '../../models/customer.model';
// import { LucideAngularModule } from 'lucide-angular';

// const STATUS_FLOW: LoanApplicationStatus[] = [
//   'incomplete',
//   'under_review_loan_officer',
//   'under_review_field_officer',
//   'under_review_branch_manager',
//   'kfs_ready',
//   'disbursed',
// ];

// function statusLabel(s: string): string {
//   return s
//     .split('_')
//     .map((w) => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase())
//     .join(' ');
// }

// /** Parsed KFS repayment schedule from JSON */
// export interface RepaymentScheduleParsed {
//   type?: string;
//   emi_type?: string;
//   anchor_date?: string;
//   start_from_next_month?: boolean;
//   annual_interest_percent?: number;
//   instalments?: { emi: number; due_date: string }[];
// }

// function parseRepaymentSchedule(raw: string | object | null | undefined): RepaymentScheduleParsed | null {
//   if (raw == null) return null;
//   if (typeof raw === 'object' && raw !== null && Array.isArray((raw as RepaymentScheduleParsed).instalments)) {
//     return raw as RepaymentScheduleParsed;
//   }
//   if (typeof raw !== 'string') return null;
//   try {
//     const parsed = JSON.parse(raw) as RepaymentScheduleParsed;
//     return parsed?.instalments ? parsed : null;
//   } catch {
//     return null;
//   }
// }

// @Component({
//   selector: 'app-loan-application-detail',
//   standalone: true,
//   imports: [RouterLink, LucideAngularModule, DatePipe, DecimalPipe],
//   template: `
//     <div class="container py-4 animate-slide-up">
//       <a routerLink="/cust/dashboard" class="backLink mb-3 d-inline-block">← Dashboard</a>
//       @if (loading()) {
//         <div class="glass-card py-5 text-center text-muted">
//           <span class="spinner-border spinner-border-sm me-2" role="status"></span>
//           Loading application…
//         </div>
//       } @else if (error()) {
//         <div class="alert alert-danger">
//           {{ error() }}
//         </div>
//       } @else if (app()) {
//         <h2 class="mb-4 fw-semibold">Application #{{ app()!.loanApplicationId }}</h2>

//         <!-- Status flow bar -->
//         <div class="glass-card mb-4 p-4">
//           <h3 class="h6 mb-3 fw-semibold">Status & flow</h3>
//           <div class="status-flow">
//             @for (step of statusSteps(); track step.status; let last = $last) {
//               <div
//                 class="status-step"
//                 [class.done]="step.done"
//                 [class.current]="step.current"
//               >
//                 <div class="status-dot"></div>
//                 <span class="status-label">{{ step.label }}</span>
//                 @if (!last) {
//                   <div class="status-connector"></div>
//                 }
//               </div>
//             }
//           </div>
//         </div>

//         <!-- Application summary -->
//         <div class="glass-card mb-4 p-4">
//           <h3 class="h6 mb-3 fw-semibold">Application details</h3>
//           <dl class="detail-dl">
//             <dt>Status</dt>
//             <dd><span class="badge" [class]="statusBadgeClass()">{{ app()!.status }}</span></dd>
//             @if (detail(); as d) {
//               <dt>Loan type</dt>
//               <dd>{{ formatLoanType(d.loanType ?? '') }}</dd>
//               @if (d.loanAmount != null) {
//                 <dt>Amount</dt>
//                 <dd>{{ d.loanAmount | number:'1.2-2' }}</dd>
//               }
//               @if (d.loanTenure != null) {
//                 <dt>Tenure (months)</dt>
//                 <dd>{{ d.loanTenure }}</dd>
//               }
//             }
//             @if (app()!.createdAt) {
//               <dt>Applied on</dt>
//               <dd>{{ app()!.createdAt | date:'mediumDate' }}</dd>
//             }
//           </dl>
//         </div>

//         <!-- KFS section when kfs_ready -->
//         @if (app()!.status === 'kfs_ready') {
//           <div class="glass-card mb-4 p-4 kfs-card">
//             <h3 class="h6 mb-3 fw-semibold">Key Fact Statement (KFS)</h3>
//             @if (kfsLoading()) {
//               <p class="text-muted mb-0">Loading KFS…</p>
//             } @else if (kfsError()) {
//               <p class="text-danger mb-0">{{ kfsError() }}</p>
//             } @else if (kfs()) {
//               <dl class="detail-dl">
//                 <dt>Loan amount</dt>
//                 <dd>{{ kfs()!.loanAmount | number:'1.2-2' }}</dd>
//                 <dt>Tenure (months)</dt>
//                 <dd>{{ kfs()!.loanTenure }}</dd>
//                 <dt>Interest rate</dt>
//                 <dd>{{ kfs()!.loanInterestRate }}%</dd>
//                 <dt>Monthly EMI</dt>
//                 <dd>{{ kfs()!.monthlyEmi | number:'1.2-2' }}</dd>
//                 @if (kfs()!.repaymentSchedule) {
//                   <dt>Repayment schedule</dt>
//                   <dd class="repayment-schedule-block">
//                     @if (parsedSchedule(); as schedule) {
//                       <div class="kfs-schedule-summary mb-3">
//                         @if (schedule.type) {
//                           <span class="badge bg-secondary me-2">Type: {{ schedule.type }}</span>
//                         }
//                         @if (schedule.emi_type) {
//                           <span class="badge bg-secondary me-2">{{ formatLabel(schedule.emi_type) }}</span>
//                         }
//                         @if (schedule.anchor_date) {
//                           <span class="text-muted small">Anchor date: {{ schedule.anchor_date }}</span>
//                         }
//                         @if (schedule.annual_interest_percent != null) {
//                           <span class="text-muted small ms-2">Annual interest: {{ schedule.annual_interest_percent }}%</span>
//                         }
//                       </div>
//                       @if (schedule.instalments && schedule.instalments.length > 0) {
//                         <div class="table-responsive">
//                           <table class="table table-sm kfs-instalments-table">
//                             <thead>
//                               <tr>
//                                 <th>#</th>
//                                 <th>Due date</th>
//                                 <th class="text-end">EMI</th>
//                               </tr>
//                             </thead>
//                             <tbody>
//                               @for (row of schedule.instalments; track $index) {
//                                 <tr>
//                                   <td>{{ $index + 1 }}</td>
//                                   <td>{{ row.due_date }}</td>
//                                   <td class="text-end">{{ row.emi | number:'1.2-2' }}</td>
//                                 </tr>
//                               }
//                             </tbody>
//                           </table>
//                         </div>
//                       }
//                     } @else {
//                       <pre class="mb-0 small kfs-schedule-raw">{{ kfs()!.repaymentSchedule }}</pre>
//                     }
//                   </dd>
//                 }
//               </dl>
//               @if (!kfsResponded()) {
//                 <div class="d-flex gap-2 mt-3 flex-wrap">
//                   <button type="button" class="btn btn-primary" (click)="submitKfsResponse(true)" [disabled]="kfsSubmitting()">
//                     Accept & proceed
//                   </button>
//                   <button type="button" class="btn btn-outline-danger" (click)="submitKfsResponse(false)" [disabled]="kfsSubmitting()">
//                     Reject
//                   </button>
//                   @if (kfsSubmitting()) {
//                     <span class="spinner-border spinner-border-sm align-middle" role="status"></span>
//                   }
//                 </div>
//               }
//             }
//           </div>
//         }

//         @if (app()!.status === 'disbursed') {
//           <div class="alert alert-success">
//             Your loan has been disbursed. View it from your <a routerLink="/cust/dashboard">dashboard</a>.
//           </div>
//         }
//         @if (app()!.status === 'rejected') {
//           <div class="alert alert-warning">
//             This application was rejected.
//           </div>
//         }
//       }
//     </div>
//   `,
//   styles: [`
//     .backLink { color: var(--color-text-muted); text-decoration: none; }
//     .backLink:hover { color: var(--color-primary-500); }
//     .detail-dl { display: grid; grid-template-columns: auto 1fr; gap: 0.5rem 1.5rem; align-items: baseline; }
//     .detail-dl dt { color: var(--color-text-muted); font-weight: 500; margin: 0; }
//     .detail-dl dd { margin: 0; }
//     .repayment-schedule-block { max-width: 100%; }
//     .kfs-schedule-summary { display: flex; flex-wrap: wrap; align-items: center; gap: 0.25rem; }
//     .kfs-instalments-table { font-size: 0.9rem; color: var(--color-text); }
//     .kfs-instalments-table th { color: var(--color-text-muted); font-weight: 500; }
//     .kfs-schedule-raw { max-height: 200px; overflow: auto; font-size: 0.85rem; }
//     .status-flow { display: flex; flex-wrap: wrap; align-items: center; gap: 0.25rem; }
//     .status-step { display: flex; align-items: center; gap: 0.35rem; position: relative; }
//     .status-dot {
//       width: 10px; height: 10px; border-radius: 50%;
//       background: var(--color-border); transition: background var(--duration-fast);
//     }
//     .status-step.done .status-dot { background: var(--color-primary-500); }
//     .status-step.current .status-dot { background: var(--color-primary-500); box-shadow: 0 0 0 3px var(--color-primary-200); }
//     .status-label { font-size: 0.8rem; color: var(--color-text-muted); white-space: nowrap; }
//     .status-step.current .status-label { color: var(--color-text); font-weight: 500; }
//     .status-connector { width: 24px; height: 2px; background: var(--color-border); margin: 0 2px; }
//     .status-step.done + .status-step .status-connector { background: var(--color-primary-300); }
//     .kfs-card { border-left: 4px solid var(--color-primary-500); }
//   `],
// })
// export class LoanApplicationDetailComponent implements OnInit {
//   private route = inject(ActivatedRoute);
//   private customer = inject(CustomerService);

//   loading = signal(true);
//   error = signal<string | null>(null);
//   app = signal<{
//     loanApplicationId: number;
//     status: LoanApplicationStatus;
//     createdAt?: string;
//     [key: string]: unknown;
//   } | null>(null);
//   detail = signal<{ loanType?: string; loanAmount?: number; loanTenure?: number; [key: string]: unknown } | null>(null);
//   kfs = signal<KfsDto | null>(null);
//   kfsLoading = signal(false);
//   kfsError = signal<string | null>(null);
//   kfsSubmitting = signal(false);
//   kfsResponded = signal(false);

//   statusSteps = computed(() => {
//     const a = this.app();
//     if (!a) return [];
//     const status = a.status as LoanApplicationStatus;
//     const idx = STATUS_FLOW.indexOf(status);
//     const effectiveIdx = idx >= 0 ? idx : (status === 'rejected' ? 0 : STATUS_FLOW.length - 1);
//     return STATUS_FLOW.map((s, i) => ({
//       status: s,
//       label: statusLabel(s),
//       done: i < effectiveIdx || status === 'disbursed',
//       current: i === effectiveIdx,
//     }));
//   });

//   statusBadgeClass = computed(() => {
//     const a = this.app();
//     if (!a) return 'bg-secondary';
//     const s = a.status;
//     if (s === 'disbursed') return 'bg-success';
//     if (s === 'rejected') return 'bg-danger';
//     if (s === 'kfs_ready') return 'bg-info';
//     return 'bg-secondary';
//   });

//   /** Parsed repayment schedule from KFS (for table display) */
//   parsedSchedule = computed(() => {
//     const k = this.kfs();
//     const raw = k?.repaymentSchedule;
//     return parseRepaymentSchedule(raw as string | object | null | undefined);
//   });

//   ngOnInit(): void {
//     const id = this.route.snapshot.paramMap.get('id');
//     const numId = id ? Number(id) : NaN;
//     if (!Number.isFinite(numId)) {
//       this.error.set('Invalid application id');
//       this.loading.set(false);
//       return;
//     }
//     this.loadApplication(numId);
//   }

//   private loadApplication(id: number): void {
//     this.loading.set(true);
//     this.error.set(null);
//     this.customer.getLoanApplicationFull(id).subscribe({
//       next: (res) => {
//         const la = res?.loan_application as { loanApplicationId: number; status: LoanApplicationStatus; createdAt?: string };
//         this.app.set(la ?? null);
//         this.detail.set((res?.detail as { loanType?: string; loanAmount?: number; loanTenure?: number; [key: string]: unknown } | null) ?? null);
//         this.loading.set(false);
//         if (la?.status === 'kfs_ready') {
//           this.loadKfs(id);
//         }
//       },
//       error: (err) => {
//         this.error.set(err?.message ?? 'Failed to load application');
//         this.loading.set(false);
//       },
//     });
//   }

//   private loadKfs(loanApplicationId: number): void {
//     this.kfsLoading.set(true);
//     this.kfsError.set(null);
//     this.customer.getKfs(loanApplicationId).subscribe({
//       next: (k) => this.kfs.set(k),
//       error: (e) => this.kfsError.set(e?.message ?? 'Failed to load KFS'),
//       complete: () => this.kfsLoading.set(false),
//     });
//   }

//   submitKfsResponse(accepted: boolean): void {
//     const a = this.app();
//     if (!a) return;
//     this.kfsSubmitting.set(true);
//     this.customer.sendKfsResponse(a.loanApplicationId, accepted).subscribe({
//       next: () => {
//         this.kfsResponded.set(true);
//         this.loadApplication(a.loanApplicationId);
//       },
//       error: (err) => {
//         this.kfsError.set(err?.message ?? 'Failed to submit response');
//       },
//       complete: () => this.kfsSubmitting.set(false),
//     });
//   }

//   formatLoanType(type: string): string {
//     return (type ?? '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
//   }

//   formatLabel(value: string): string {
//     return (value ?? '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
//   }
// }

import {
  Component,
  inject,
  OnInit,
  signal,
  computed,
} from '@angular/core';
import { ActivatedRoute, RouterLink, Router } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { CustomerService } from '../../services/customer.service';
import {
  LoanApplicationStatus,
  KfsDto,
} from '../../models/customer.model';
import { LucideAngularModule } from 'lucide-angular';

/**
 * Tracker flow (cleaned):
 * - REMOVED: 'under_review_field_officer'
 * - REMOVED: 'incomplete' (we redirect on incomplete; no need to show it in tracker)
 */
const STATUS_FLOW: LoanApplicationStatus[] = [
  'under_review_loan_officer',
  'under_review_branch_manager',
  'kfs_ready',
  'disbursed',
];

function statusLabel(s: string): string {
  return s
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase())
    .join(' ');
}

/** Parsed KFS repayment schedule from JSON */
export interface RepaymentScheduleParsed {
  type?: string;
  emi_type?: string;
  anchor_date?: string;
  start_from_next_month?: boolean;
  annual_interest_percent?: number;
  instalments?: { emi: number; due_date: string }[];
}

function parseRepaymentSchedule(raw: string | object | null | undefined): RepaymentScheduleParsed | null {
  if (raw == null) return null;
  if (typeof raw === 'object' && raw !== null && Array.isArray((raw as RepaymentScheduleParsed).instalments)) {
    return raw as RepaymentScheduleParsed;
  }
  if (typeof raw !== 'string') return null;
  try {
    const parsed = JSON.parse(raw) as RepaymentScheduleParsed;
    return parsed?.instalments ? parsed : null;
  } catch {
    return null;
  }
}

@Component({
  selector: 'app-loan-application-detail',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, DatePipe, DecimalPipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <a routerLink="/cust/dashboard" class="backLink mb-3 d-inline-block">← Dashboard</a>
      @if (loading()) {
        <div class="glass-card py-5 text-center text-muted">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading application…
        </div>
      } @else if (error()) {
        <div class="alert alert-danger">
          {{ error() }}
        </div>
      } @else if (app()) {
        <h2 class="mb-4 fw-semibold">Application #{{ app()!.loanApplicationId }}</h2>

        <!-- Status flow bar (always visible for non-incomplete statuses) -->
        <div class="glass-card mb-4 p-4">
          <h3 class="h6 mb-3 fw-semibold">Status &amp; flow</h3>

          <!-- Tracker -->
          <nav class="status-flow" aria-label="Application status">
            @for (step of statusSteps(); track step.status; let last = $last) {
              <div
                class="status-step"
                [class.done]="step.done"
                [class.current]="step.current"
                [attr.aria-current]="step.current ? 'step' : null"
              >
                <div class="status-dot" aria-hidden="true"></div>
                <span class="status-label">{{ step.label }}</span>
                @if (!last) {
                  <div class="status-connector" aria-hidden="true"></div>
                }
              </div>
            }
          </nav>
        </div>

        <!-- Application summary -->
        <div class="glass-card mb-4 p-4">
          <h3 class="h6 mb-3 fw-semibold">Application details</h3>
          <dl class="detail-dl">
            <dt>Status</dt>
            <dd><span class="badge" [class]="statusBadgeClass()">{{ app()!.status }}</span></dd>
            @if (detail(); as d) {
              <dt>Loan type</dt>
              <dd>{{ formatLoanType(d.loanType ?? '') }}</dd>
              @if (d.loanAmount != null) {
                <dt>Amount</dt>
                <dd>{{ d.loanAmount | number:'1.2-2' }}</dd>
              }
              @if (d.loanTenure != null) {
                <dt>Tenure (months)</dt>
                <dd>{{ d.loanTenure }}</dd>
              }
            }
            @if (app()!.createdAt) {
              <dt>Applied on</dt>
              <dd>{{ app()!.createdAt | date:'mediumDate' }}</dd>
            }
          </dl>
        </div>

        <!-- KFS section when kfs_ready -->
        @if (app()!.status === 'kfs_ready') {
          <div class="glass-card mb-4 p-4 kfs-card">
            <h3 class="h6 mb-3 fw-semibold">Key Fact Statement (KFS)</h3>
            @if (kfsLoading()) {
              <p class="text-muted mb-0">Loading KFS…</p>
            } @else if (kfsError()) {
              <p class="text-danger mb-0">{{ kfsError() }}</p>
            } @else if (kfs()) {
              <dl class="detail-dl">
                <dt>Loan amount</dt>
                <dd>{{ kfs()!.loanAmount | number:'1.2-2' }}</dd>
                <dt>Tenure (months)</dt>
                <dd>{{ kfs()!.loanTenure }}</dd>
                <dt>Interest rate</dt>
                <dd>{{ kfs()!.loanInterestRate }}%</dd>
                <dt>Monthly EMI</dt>
                <dd>{{ kfs()!.monthlyEmi | number:'1.2-2' }}</dd>
                @if (kfs()!.repaymentSchedule) {
                  <dt>Repayment schedule</dt>
                  <dd class="repayment-schedule-block">
                    @if (parsedSchedule(); as schedule) {
                      <div class="kfs-schedule-summary mb-3">
                        @if (schedule.type) {
                          <span class="badge bg-secondary me-2">Type: {{ schedule.type }}</span>
                        }
                        @if (schedule.emi_type) {
                          <span class="badge bg-secondary me-2">{{ formatLabel(schedule.emi_type) }}</span>
                        }
                        @if (schedule.anchor_date) {
                          <span class="text-muted small">Anchor date: {{ schedule.anchor_date }}</span>
                        }
                        @if (schedule.annual_interest_percent != null) {
                          <span class="text-muted small ms-2">Annual interest: {{ schedule.annual_interest_percent }}%</span>
                        }
                      </div>
                      @if (schedule.instalments && schedule.instalments.length > 0) {
                        <div class="table-responsive">
                          <table class="table table-sm kfs-instalments-table">
                            <thead>
                              <tr>
                                <th>#</th>
                                <th>Due date</th>
                                <th class="text-end">EMI</th>
                              </tr>
                            </thead>
                            <tbody>
                              @for (row of schedule.instalments; track $index) {
                                <tr>
                                  <td>{{ $index + 1 }}</td>
                                  <td>{{ row.due_date }}</td>
                                  <td class="text-end">{{ row.emi | number:'1.2-2' }}</td>
                                </tr>
                              }
                            </tbody>
                          </table>
                        </div>
                      }
                    } @else {
                      <pre class="mb-0 small kfs-schedule-raw">{{ kfs()!.repaymentSchedule }}</pre>
                    }
                  </dd>
                }
              </dl>
              @if (!kfsResponded()) {
                <div class="d-flex gap-2 mt-3 flex-wrap">
                  <button type="button" class="btn btn-primary" (click)="submitKfsResponse(true)" [disabled]="kfsSubmitting()">
                    Accept &amp; proceed
                  </button>
                  <button type="button" class="btn btn-outline-danger" (click)="submitKfsResponse(false)" [disabled]="kfsSubmitting()">
                    Reject
                  </button>
                  @if (kfsSubmitting()) {
                    <span class="spinner-border spinner-border-sm align-middle" role="status"></span>
                  }
                </div>
              }
            }
          </div>
        }

        @if (app()!.status === 'disbursed') {
          <div class="alert alert-success">
            Your loan has been disbursed. View it from your <a routerLink="/cust/dashboard">dashboard</a>.
          </div>
        }
        @if (app()!.status === 'rejected') {
          <div class="alert alert-warning">
            This application was rejected.
          </div>
        }
      }
    </div>
  `,
  styles: [`
    .backLink { color: var(--color-text-muted); text-decoration: none; }
    .backLink:hover { color: var(--color-primary-500); }
    .detail-dl { display: grid; grid-template-columns: auto 1fr; gap: 0.5rem 1.5rem; align-items: baseline; }
    .detail-dl dt { color: var(--color-text-muted); font-weight: 500; margin: 0; }
    .detail-dl dd { margin: 0; }
    .repayment-schedule-block { max-width: 100%; }
    .kfs-schedule-summary { display: flex; flex-wrap: wrap; align-items: center; gap: 0.25rem; }
    .kfs-instalments-table { font-size: 0.9rem; color: var(--color-text); }
    .kfs-instalments-table th { color: var(--color-text-muted); font-weight: 500; }
    .kfs-schedule-raw { max-height: 200px; overflow: auto; font-size: 0.85rem; }
    .kfs-card { border-left: 4px solid var(--color-primary-500); }

    /* ===== Status flow: visual refresh (UI only) ===== */
    .status-flow {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0.75rem 1rem;
      position: relative;
      padding: 0.25rem 0;
    }

    .status-step {
      display: inline-flex;
      align-items: center;
      gap: 0.5rem;
      position: relative;
      min-height: 32px;
    }

    .status-label {
      font-size: 0.85rem;
      color: var(--color-text-muted);
      white-space: nowrap;
      transition: color var(--duration-fast, .15s) ease;
    }

    .status-dot {
      width: 18px;
      height: 18px;
      border-radius: 50%;
      background: var(--color-surface, #f1f5f9);
      border: 2px solid var(--color-border, #e5e7eb);
      position: relative;
      transition: all var(--duration-fast, .15s) ease;
      box-shadow: 0 0 0 0 rgba(0,0,0,0);
    }

    /* Connector between steps */
    .status-connector {
      width: 40px;
      height: 3px;
      border-radius: 2px;
      background: var(--color-border, #e5e7eb);
      transition: background var(--duration-fast, .15s) ease, opacity var(--duration-fast, .15s) ease;
      opacity: .9;
      margin: 0 2px;
    }

    /* DONE: filled dot, checkmark, primary connector */
    .status-step.done .status-dot {
      background: var(--color-primary-500, #0ea5e9);
      border-color: var(--color-primary-500, #0ea5e9);
      box-shadow: 0 0 0 3px color-mix(in oklab, var(--color-primary-500, #0ea5e9) 18%, transparent);
    }
    .status-step.done .status-dot::after {
      content: '';
      position: absolute;
      inset: 0;
      mask: url("data:image/svg+xml,%3Csvg width='16' height='16' viewBox='0 0 24 24' fill='%23fff' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M20.285 6.709a1 1 0 0 1 0 1.414l-9.19 9.19a1 1 0 0 1-1.414 0l-5.09-5.09a1 1 0 1 1 1.414-1.414l4.383 4.383 8.483-8.483a1 1 0 0 1 1.414 0z'/%3E%3C/svg%3E") center / 12px 12px no-repeat;
      background: #fff;
    }
    .status-step.done + .status-step .status-connector {
      background: var(--color-primary-400, #38bdf8);
      opacity: 1;
    }
    .status-step.done .status-label {
      color: var(--color-text, #111827);
    }

    /* CURRENT: ring highlight, bold label */
    .status-step.current .status-dot {
      background: #fff;
      border-color: var(--color-primary-500, #0ea5e9);
      box-shadow: 0 0 0 4px color-mix(in oklab, var(--color-primary-500, #0ea5e9) 25%, transparent);
    }
    .status-step.current .status-label {
      color: var(--color-text, #111827);
      font-weight: 600;
    }
    .status-step.current + .status-step .status-connector {
      background: linear-gradient(90deg, var(--color-primary-400, #38bdf8) 0%, var(--color-border, #e5e7eb) 100%);
      opacity: 1;
    }

    /* UPCOMING: muted */
    .status-step:not(.done):not(.current) .status-dot {
      background: var(--color-surface, #f8fafc);
      border-color: var(--color-border, #e5e7eb);
    }
    .status-step:not(.done):not(.current) .status-label {
      color: var(--color-text-muted, #6b7280);
    }

    /* Compact on smaller screens */
    @media (max-width: 576px) {
      .status-flow { gap: 0.5rem 0.75rem; }
      .status-label { font-size: 0.8rem; }
      .status-connector { width: 28px; }
      .status-dot { width: 16px; height: 16px; }
    }
  `],
})
export class LoanApplicationDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private customer = inject(CustomerService);
  private router = inject(Router);

  loading = signal(true);
  error = signal<string | null>(null);
  app = signal<{
    loanApplicationId: number;
    status: LoanApplicationStatus;
    createdAt?: string;
    [key: string]: unknown;
  } | null>(null);
  detail = signal<{ loanType?: string; loanAmount?: number; loanTenure?: number; [key: string]: unknown } | null>(null);
  kfs = signal<KfsDto | null>(null);
  kfsLoading = signal(false);
  kfsError = signal<string | null>(null);
  kfsSubmitting = signal(false);
  kfsResponded = signal(false);

  statusSteps = computed(() => {
    const a = this.app();
    if (!a) return [];
    const status = a.status as LoanApplicationStatus;

    // Since 'incomplete' and 'under_review_field_officer' are removed from the FLOW,
    // compute effective index against the current STATUS_FLOW only.
    const idx = STATUS_FLOW.indexOf(status);
    const effectiveIdx = idx >= 0 ? idx : (status === 'rejected' ? 0 : STATUS_FLOW.length - 1);

    return STATUS_FLOW.map((s, i) => ({
      status: s,
      label: statusLabel(s),
      done: i < effectiveIdx || status === 'disbursed',
      current: i === effectiveIdx,
    }));
  });

  statusBadgeClass = computed(() => {
    const a = this.app();
    if (!a) return 'bg-secondary';
    const s = a.status;
    if (s === 'disbursed') return 'bg-success';
    if (s === 'rejected') return 'bg-danger';
    if (s === 'kfs_ready') return 'bg-info';
    return 'bg-secondary';
  });

  /** Parsed repayment schedule from KFS (for table display) */
  parsedSchedule = computed(() => {
    const k = this.kfs();
    const raw = k?.repaymentSchedule;
    return parseRepaymentSchedule(raw as string | object | null | undefined);
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    const numId = id ? Number(id) : NaN;
    if (!Number.isFinite(numId)) {
      this.error.set('Invalid application id');
      this.loading.set(false);
      return;
    }
    this.loadApplication(numId);
  }

  private loadApplication(id: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.customer.getLoanApplicationFull(id).subscribe({
      next: (res) => {
        const la = res?.loan_application as { loanApplicationId: number; status: LoanApplicationStatus; createdAt?: string };
        this.app.set(la ?? null);
        this.detail.set((res?.detail as { loanType?: string; loanAmount?: number; loanTenure?: number; [key: string]: unknown } | null) ?? null);
        this.loading.set(false);

        // If INCOMPLETE, redirect user to continue that application instead of showing tracker
        if (la?.status === 'incomplete') {
          this.router.navigate(['/cust/applications/new'], { queryParams: { id: la.loanApplicationId } });
          return;
        }

        if (la?.status === 'kfs_ready') {
          this.loadKfs(id);
        }
      },
      error: (err) => {
        this.error.set(err?.message ?? 'Failed to load application');
        this.loading.set(false);
      },
    });
  }

  private loadKfs(loanApplicationId: number): void {
    this.kfsLoading.set(true);
    this.kfsError.set(null);
    this.customer.getKfs(loanApplicationId).subscribe({
      next: (k) => this.kfs.set(k),
      error: (e) => this.kfsError.set(e?.message ?? 'Failed to load KFS'),
      complete: () => this.kfsLoading.set(false),
    });
  }

  submitKfsResponse(accepted: boolean): void {
    const a = this.app();
    if (!a) return;
    this.kfsSubmitting.set(true);
    this.customer.sendKfsResponse(a.loanApplicationId, accepted).subscribe({
      next: () => {
        this.kfsResponded.set(true);
        this.loadApplication(a.loanApplicationId);
      },
      error: (err) => {
        this.kfsError.set(err?.message ?? 'Failed to submit response');
      },
      complete: () => this.kfsSubmitting.set(false),
    });
  }

  formatLoanType(type: string): string {
    return (type ?? '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
  }

  formatLabel(value: string): string {
    return (value ?? '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
  }
}
