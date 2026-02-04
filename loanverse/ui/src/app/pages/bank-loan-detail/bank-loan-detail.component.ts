import {
  Component,
  inject,
  OnInit,
  signal,
  computed,
} from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import {
  LoanDetailsDto,
  TransactionEntryDto,
} from '../../models/customer.model';

@Component({
  selector: 'app-bank-loan-detail',
  standalone: true,
  imports: [RouterLink, DecimalPipe, DatePipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <a routerLink="/bank/loans" class="backLink mb-3 d-inline-block">← Loans</a>
      @if (loading()) {
        <div class="glass-card py-5 text-center text-muted">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading loan…
        </div>
      } @else if (error()) {
        <div class="alert alert-danger">
          {{ error() }}
        </div>
      } @else if (loan()) {
        <h2 class="mb-4 fw-semibold">Loan #{{ loan()!.loanId }}</h2>

        <div class="row g-3 mb-4">
          <div class="col-md-6 col-lg-3">
            <div class="glass-card p-4 h-100 loan-summary-card">
              <span class="loan-summary-label">Outstanding</span>
              <p class="loan-summary-value mb-0">{{ loan()!.totalOutstanding | number:'1.2-2' }}</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-card p-4 h-100 loan-summary-card">
              <span class="loan-summary-label">Limit</span>
              <p class="loan-summary-value mb-0">{{ loan()!.totalLimit | number:'1.2-2' }}</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-card p-4 h-100 loan-summary-card">
              <span class="loan-summary-label">Interest rate</span>
              <p class="loan-summary-value mb-0">{{ loan()!.currentInterestRate }}%</p>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="glass-card p-4 h-100 loan-summary-card">
              <span class="loan-summary-label">Monthly EMI</span>
              <p class="loan-summary-value mb-0">{{ loan()!.monthlyEmi | number:'1.2-2' }}</p>
            </div>
          </div>
        </div>

        <div class="glass-card mb-4 p-4">
          <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
            <h3 class="h6 mb-0 fw-semibold">Loan details</h3>
            <span class="badge" [class]="statusBadgeClass()">{{ loan()!.status }}</span>
          </div>
          <dl class="detail-dl">
            <dt>Total credits</dt>
            <dd>{{ loan()!.totalCredits | number:'1.2-2' }}</dd>
            <dt>Total debits</dt>
            <dd>{{ loan()!.totalDebits | number:'1.2-2' }}</dd>
          </dl>
        </div>

        <div class="glass-card mb-4 p-4">
          <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
            <h3 class="h6 mb-0 fw-semibold">Last 10 transactions</h3>
            <button type="button" class="btn btn-sm btn-outline-primary" (click)="downloadStatement()" [disabled]="statementDownloading()">
              @if (statementDownloading()) {
                <span class="spinner-border spinner-border-sm me-1" role="status"></span>
              }
              Download statement
            </button>
          </div>
          @if (transactionsLoading()) {
            <p class="text-muted mb-0">Loading transactions…</p>
          } @else if (transactions().length === 0) {
            <p class="text-muted mb-0">No transactions yet.</p>
          } @else {
            <div class="table-responsive">
              <table class="table table-sm table-hover mb-0">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Description</th>
                    <th>Type</th>
                    <th class="text-end">Amount</th>
                  </tr>
                </thead>
                <tbody>
                  @for (tx of transactions(); track tx.transactionId) {
                    <tr>
                      <td>{{ tx.timeStamp | date:'short' }}</td>
                      <td>{{ tx.description || '—' }}</td>
                      <td><span class="badge" [class.bg-success]="tx.type === 'credit'" [class.bg-secondary]="tx.type === 'debit'">{{ tx.type }}</span></td>
                      <td class="text-end" [class.text-success]="tx.type === 'credit'" [class.text-danger]="tx.type === 'debit'">
                        {{ tx.type === 'credit' ? '+' : '-' }}{{ tx.amount | number:'1.2-2' }}
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .backLink { color: var(--color-text-muted); text-decoration: none; }
    .backLink:hover { color: var(--color-primary-500); }
    .detail-dl { display: grid; grid-template-columns: auto 1fr; gap: 0.5rem 1.5rem; align-items: baseline; }
    .detail-dl dt { color: var(--color-text-muted); font-weight: 500; margin: 0; }
    .detail-dl dd { margin: 0; }
    .loan-summary-card { border-left: 4px solid var(--color-primary-500); }
    .loan-summary-label { font-size: 0.8rem; color: var(--color-text-muted); }
    .loan-summary-value { font-size: 1.25rem; font-weight: 600; color: var(--color-text); }
    .table { color: var(--color-text); }
    .table th { color: var(--color-text-muted); font-weight: 500; }
  `],
})
export class BankLoanDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private bank = inject(BankService);

  loading = signal(true);
  error = signal<string | null>(null);
  loan = signal<LoanDetailsDto | null>(null);
  transactions = signal<TransactionEntryDto[]>([]);
  transactionsLoading = signal(false);
  statementDownloading = signal(false);

  statusBadgeClass = computed(() => {
    const l = this.loan();
    if (!l) return 'bg-secondary';
    const s = l.status;
    if (s === 'normal') return 'bg-success';
    if (s === 'closed') return 'bg-secondary';
    if (s === 'npa' || s?.toString().startsWith('month_delay')) return 'bg-warning text-dark';
    return 'bg-secondary';
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    const numId = id ? Number(id) : NaN;
    if (!Number.isFinite(numId)) {
      this.error.set('Invalid loan id');
      this.loading.set(false);
      return;
    }
    this.loadLoan(numId);
  }

  private loadLoan(loanId: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.bank.getLoanById(loanId).subscribe({
      next: (l) => {
        this.loan.set(l);
        this.loading.set(false);
        this.loadTransactions(loanId);
      },
      error: (err) => {
        this.error.set(err?.message ?? 'Failed to load loan');
        this.loading.set(false);
      },
    });
  }

  private loadTransactions(loanId: number): void {
    this.transactionsLoading.set(true);
    this.bank.getAccountStatement(loanId, 0, 10).subscribe({
      next: (page) => {
        this.transactions.set(page?.content ?? []);
        this.transactionsLoading.set(false);
      },
      error: () => {
        this.transactions.set([]);
        this.transactionsLoading.set(false);
      },
    });
  }

  downloadStatement(): void {
    const l = this.loan();
    if (!l) return;
    this.statementDownloading.set(true);
    this.bank.getAccountStatement(l.loanId, 0, 10000).subscribe({
      next: (page) => {
        const rows = page?.content ?? [];
        const csv = this.toCsv(rows);
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        this.bank.triggerBlobDownload(blob, `loan-${l.loanId}-statement.csv`);
      },
      error: () => {},
      complete: () => this.statementDownloading.set(false),
    });
  }

  private toCsv(rows: TransactionEntryDto[]): string {
    const header = 'Date,Description,Type,Amount\n';
    const lines = rows.map((tx) => {
      const date = tx.timeStamp ? new Date(tx.timeStamp).toISOString() : '';
      const desc = (tx.description ?? '').replace(/"/g, '""');
      const type = tx.type ?? '';
      const amount = tx.amount ?? 0;
      return `"${date}","${desc}","${type}",${amount}`;
    });
    return header + lines.join('\n');
  }
}
