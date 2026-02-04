import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import type { BankLoanListItem, LoanFilterParams } from '../../models/bank.model';

@Component({
  selector: 'app-bank-loans-page',
  standalone: true,
  imports: [RouterLink, DatePipe, DecimalPipe, PageHeaderComponent],
  template: `
    <app-page-header title="Loans" [backLink]="'/bank/dashboard'" />
    <div class="container-fluid animate-slide-up">
      <!-- Filters -->
      <div class="glass-card mb-4 p-4">
        <h3 class="h6 mb-3 fw-semibold">Filters</h3>
        <div class="row g-3">
          <div class="col-md-2">
            <label class="form-label small">Status</label>
            <select class="form-select form-select-sm" [value]="filters().status" (change)="onFilterChange('status', $any($event.target).value)">
              <option value="">All</option>
              <option value="normal">Normal</option>
              <option value="month_delay_1">Month delay 1</option>
              <option value="month_delay_2">Month delay 2</option>
              <option value="npa">NPA</option>
              <option value="closed">Closed</option>
            </select>
          </div>
          <div class="col-md-2">
            <label class="form-label small">Search (Loan ID)</label>
            <input type="text" class="form-control form-control-sm" placeholder="Loan ID" [value]="searchId()" (input)="searchId.set($any($event.target).value)" (keyup.enter)="load()" />
          </div>
          <div class="col-md-2 d-flex align-items-end">
            <button type="button" class="btn btn-primary btn-sm me-2" (click)="load()">Apply</button>
            <button type="button" class="btn btn-outline-secondary btn-sm" (click)="resetFilters()">Reset</button>
          </div>
        </div>
      </div>

      @if (loading()) {
        <div class="glass-card py-5 text-center text-muted">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading loans…
        </div>
      } @else if (error()) {
        <div class="alert alert-danger">{{ error() }}</div>
      } @else {
        <div class="glass-card overflow-hidden">
          <div class="table-responsive">
            <table class="table table-hover mb-0">
              <thead>
                <tr>
                  <th>Loan ID</th>
                  <th>Outstanding</th>
                  <th>Limit</th>
                  <th>Interest %</th>
                  <th>Status</th>
                  <th>Created</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (row of list(); track row.loanId) {
                  <tr>
                    <td>{{ row.loanId }}</td>
                    <td>{{ row.totalOutstanding != null ? (row.totalOutstanding | number:'1.2-2') : '—' }}</td>
                    <td>{{ row.totalLimit != null ? (row.totalLimit | number:'1.2-2') : '—' }}</td>
                    <td>{{ row.currentInterestRate != null ? row.currentInterestRate : '—' }}</td>
                    <td><span class="badge" [class]="statusBadge(row.status)">{{ row.status ?? '—' }}</span></td>
                    <td>{{ row.createdAt ? (row.createdAt | date:'short') : '—' }}</td>
                    <td class="text-end">
                      <a [routerLink]="['/bank/loan', row.loanId]" class="btn btn-sm btn-primary">View details</a>
                    </td>
                  </tr>
                } @empty {
                  <tr><td colspan="7" class="text-center text-muted py-4">No loans found.</td></tr>
                }
              </tbody>
            </table>
          </div>
          @if (totalPages() > 1) {
            <div class="d-flex justify-content-between align-items-center p-3 border-top">
              <span class="small text-muted">Page {{ page() + 1 }} of {{ totalPages() }} ({{ totalElements() }} total)</span>
              <div class="d-flex gap-1">
                <button type="button" class="btn btn-sm btn-outline-secondary" [disabled]="page() === 0" (click)="setPage(page() - 1)">Previous</button>
                <button type="button" class="btn btn-sm btn-outline-secondary" [disabled]="page() >= totalPages() - 1" (click)="setPage(page() + 1)">Next</button>
              </div>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .table { color: var(--color-text); }
    .table th { color: var(--color-text-muted); font-weight: 500; }
  `],
})
export class BankLoansPageComponent implements OnInit {
  private bank = inject(BankService);

  loading = signal(true);
  error = signal<string | null>(null);
  list = signal<BankLoanListItem[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  page = signal(0);
  pageSize = 10;
  filters = signal<LoanFilterParams>({ page: 0, size: 10, sort: 'createdAt,desc' });
  searchId = signal('');

  ngOnInit(): void {
    this.load();
  }

  onFilterChange(key: keyof LoanFilterParams, value: string | number | undefined): void {
    this.filters.update((f) => ({ ...f, [key]: value === '' ? undefined : value, page: 0 }));
  }

  resetFilters(): void {
    this.filters.set({ page: 0, size: this.pageSize, sort: 'createdAt,desc' });
    this.searchId.set('');
    this.load();
  }

  setPage(p: number): void {
    this.filters.update((f) => ({ ...f, page: p }));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    const f = this.filters();
    const req: LoanFilterParams = {
      ...f,
      page: f.page ?? 0,
      size: f.size ?? this.pageSize,
    };
    this.bank.getLoans(req).subscribe({
      next: (res) => {
        let content = res?.content ?? [];
        const id = this.searchId().trim();
        if (id) {
          const num = Number(id);
          if (Number.isFinite(num)) content = content.filter((l) => l.loanId === num);
        }
        this.list.set(content);
        this.totalElements.set(res?.totalElements ?? content.length);
        this.totalPages.set(Math.max(1, res?.totalPages ?? 1));
        this.page.set(res?.number ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.message ?? 'Failed to load loans');
        this.loading.set(false);
      },
    });
  }

  statusBadge(s?: string): string {
    if (!s) return 'bg-secondary';
    if (s === 'normal') return 'bg-success';
    if (s === 'closed') return 'bg-secondary';
    if (s === 'npa' || s?.startsWith('month_delay')) return 'bg-warning text-dark';
    return 'bg-secondary';
  }
}
