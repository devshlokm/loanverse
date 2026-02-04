import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import type { CollateralListItem, CollateralFilterParams } from '../../models/bank.model';

@Component({
  selector: 'app-collateral-page',
  standalone: true,
  imports: [RouterLink, DatePipe, DecimalPipe, PageHeaderComponent],
  template: `
    <app-page-header title="Collateral" [backLink]="'/bank/dashboard'" />
    <div class="container-fluid animate-slide-up">
      <!-- Filters -->
      <div class="glass-card mb-4 p-4">
        <h3 class="h6 mb-3 fw-semibold">Filters</h3>
        <div class="row g-3">
          <div class="col-md-2">
            <label class="form-label small">Status</label>
            <select class="form-select form-select-sm" [value]="filters().status" (change)="onFilterChange('status', $any($event.target).value)">
              <option value="">All</option>
              <option value="under_review">Under review</option>
              <option value="active">Active</option>
              <option value="eligible_for_auction">Eligible for auction</option>
              <option value="released">Released</option>
            </select>
          </div>
          <div class="col-md-2">
            <label class="form-label small">Type</label>
            <select class="form-select form-select-sm" [value]="filters().type" (change)="onFilterChange('type', $any($event.target).value)">
              <option value="">All</option>
              <option value="property">Property</option>
              <option value="auto">Auto</option>
              <option value="jewellery">Jewellery</option>
              <option value="securities">Securities</option>
            </select>
          </div>
          <div class="col-md-2">
            <label class="form-label small">Search (ID)</label>
            <input type="text" class="form-control form-control-sm" placeholder="Collateral ID" [value]="searchId()" (input)="searchId.set($any($event.target).value)" (keyup.enter)="load()" />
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
          Loading collateral…
        </div>
      } @else if (error()) {
        <div class="alert alert-danger">{{ error() }}</div>
      } @else {
        <div class="glass-card overflow-hidden">
          <div class="table-responsive">
            <table class="table table-hover mb-0">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Type</th>
                  <th>Status</th>
                  <th>Valuation</th>
                  <th>Loan</th>
                  <th>Created</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (row of list(); track row.collateralId) {
                  <tr>
                    <td>{{ row.collateralId }}</td>
                    <td>{{ formatType(row.collateralType) }}</td>
                    <td><span class="badge" [class]="statusBadge(row.status)">{{ row.status ?? '—' }}</span></td>
                    <td>{{ row.valuation != null ? (row.valuation | number:'1.2-2') : '—' }}</td>
                    <td>
                      @if (row.loan?.loanId) {
                        <a [routerLink]="['/bank/loan', row.loan?.loanId]">Loan #{{ row.loan?.loanId }}</a>
                      } @else {
                        —
                      }
                    </td>
                    <td>{{ row.createdAt ? (row.createdAt | date:'short') : '—' }}</td>
                    <td class="text-end">
                      @if (row.loan?.loanId) {
                        <a [routerLink]="['/bank/loan', row.loan?.loanId]" class="btn btn-sm btn-outline-primary me-1">View loan</a>
                      }
                      @if (canIssueNoc(row)) {
                        <button type="button" class="btn btn-sm btn-success me-1" (click)="issueNoc(row)" [disabled]="issuingId() === row.collateralId">
                          {{ issuingId() === row.collateralId ? 'Issuing…' : 'Issue NOC' }}
                        </button>
                      }
                      @if (row.status === 'released') {
                        <button type="button" class="btn btn-sm btn-outline-secondary" (click)="downloadNoc(row)">Download NOC</button>
                      }
                    </td>
                  </tr>
                } @empty {
                  <tr><td colspan="7" class="text-center text-muted py-4">No collateral found.</td></tr>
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
export class CollateralPageComponent implements OnInit {
  private bank = inject(BankService);

  loading = signal(true);
  error = signal<string | null>(null);
  list = signal<CollateralListItem[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  page = signal(0);
  pageSize = 10;
  filters = signal<CollateralFilterParams>({ page: 0, size: 10, sort: 'createdAt,desc' });
  searchId = signal('');
  issuingId = signal<number | null>(null);

  ngOnInit(): void {
    this.load();
  }

  onFilterChange(key: keyof CollateralFilterParams, value: string | number | boolean | undefined): void {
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
    const params: CollateralFilterParams = {
      ...f,
      page: f.page ?? 0,
      size: f.size ?? this.pageSize,
    };
    this.bank.getCollateralData(params).subscribe({
      next: (res) => {
        let content = res?.content ?? [];
        const id = this.searchId().trim();
        if (id) {
          const num = Number(id);
          if (Number.isFinite(num)) content = content.filter((c) => c.collateralId === num);
        }
        this.list.set(content);
        this.totalElements.set(res?.totalElements ?? content.length);
        this.totalPages.set(Math.max(1, res?.totalPages ?? 1));
        this.page.set(res?.number ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.message ?? 'Failed to load collateral');
        this.loading.set(false);
      },
    });
  }

  canIssueNoc(row: CollateralListItem): boolean {
    return row.status === 'active' && row.loan?.status === 'closed';
  }

  issueNoc(row: CollateralListItem): void {
    this.issuingId.set(row.collateralId);
    this.bank.issueNoc(row.collateralId).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(err?.message ?? 'Failed to issue NOC'),
      complete: () => this.issuingId.set(null),
    });
  }

  downloadNoc(row: CollateralListItem): void {
    const text = [
      'NO OBJECTION CERTIFICATE (NOC)',
      '',
      `This is to certify that the collateral (ID: ${row.collateralId}) has been released.`,
      `Type: ${this.formatType(row.collateralType)}.`,
      `Valuation: ${row.valuation != null ? row.valuation : 'N/A'}.`,
      '',
      'The above collateral is hereby released and no longer held against any loan.',
      '',
      `Generated on ${new Date().toISOString().slice(0, 10)}.`,
    ].join('\n');
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
    this.bank.triggerBlobDownload(blob, `noc-collateral-${row.collateralId}.txt`);
  }

  formatType(t?: string): string {
    return (t ?? '').replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase()) || '—';
  }

  statusBadge(s?: string): string {
    if (!s) return 'bg-secondary';
    if (s === 'released') return 'bg-success';
    if (s === 'active') return 'bg-primary';
    if (s === 'eligible_for_auction') return 'bg-info';
    return 'bg-secondary';
  }
}
