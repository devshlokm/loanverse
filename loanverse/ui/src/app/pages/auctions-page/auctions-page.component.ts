import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, timeout, catchError } from 'rxjs/operators';
import { of } from 'rxjs';
import { BankService } from '../../services/bank.service';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import type {
  CollateralListItem,
  AuctionListItem,
  ScheduleAuctionRequest,
} from '../../models/bank.model';

type CalendarCell = { date: Date; dateKey: string; isCurrentMonth: boolean; auctions: AuctionListItem[] };

@Component({
  selector: 'app-auctions-page',
  standalone: true,
  imports: [DatePipe, DecimalPipe, FormsModule, PageHeaderComponent],
  template: `
    <div class="auctions-page container-fluid animate-slide-up">
      <app-page-header title="Auctions" [backLink]="'/bank/dashboard'" />

      <!-- Card 1: Collateral eligible for auction -->
      <section class="glass-card mb-4 p-4" aria-label="Eligible collateral">
        <h2 class="h5 mb-2 fw-semibold text-body">Collateral eligible for auction</h2>
        <p class="small text-body-secondary mb-3">Select a collateral to schedule an auction. Use the calendar below to view or schedule.</p>
        <div class="row g-3 mb-3">
          <div class="col-md-2">
            <label class="form-label small">Type</label>
            <select class="form-select form-select-sm" [value]="filterType()" (change)="filterType.set($any($event.target).value)">
              <option value="">All</option>
              <option value="property">Property</option>
              <option value="auto">Auto</option>
              <option value="jewellery">Jewellery</option>
              <option value="securities">Securities</option>
            </select>
          </div>
          <div class="col-md-2">
            <label class="form-label small">Search (ID)</label>
            <input type="text" class="form-control form-control-sm" placeholder="Collateral ID" [value]="searchId()" (input)="searchId.set($any($event.target).value)" (keyup.enter)="loadEligible()" />
          </div>
          <div class="col-md-2 d-flex align-items-end">
            <button type="button" class="btn btn-primary btn-sm me-2" (click)="loadEligible()">Apply</button>
            <button type="button" class="btn btn-outline-secondary btn-sm" (click)="resetEligibleFilters()">Reset</button>
          </div>
        </div>
        @if (eligibleError()) {
          <div class="alert alert-danger small">{{ eligibleError() }}</div>
        }
        <div class="table-responsive">
          <table class="table table-hover table-sm mb-0">
            <thead>
              <tr>
                <th></th>
                <th>ID</th>
                <th>Type</th>
                <th>Valuation</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              @if (loadingEligible()) {
                <tr><td colspan="5" class="text-center text-body-secondary py-4"><span class="spinner-border spinner-border-sm me-2"></span>Loading…</td></tr>
              } @else {
                @for (row of filteredEligible(); track row.collateralId) {
                  <tr
                    role="button"
                    [class.table-primary]="selectedCollateral()?.collateralId === row.collateralId"
                    (click)="selectCollateral(row)"
                  >
                    <td>
                      <input type="radio" [checked]="selectedCollateral()?.collateralId === row.collateralId" (click)="$event.stopPropagation()" />
                    </td>
                    <td>{{ row.collateralId }}</td>
                    <td>{{ formatType(row.collateralType) }}</td>
                    <td>{{ row.valuation != null ? (row.valuation | number:'1.2-2') : '—' }}</td>
                    <td><span class="badge bg-info">{{ row.status ?? '—' }}</span></td>
                  </tr>
                }
                @empty {
                  <tr><td colspan="5" class="text-center text-body-secondary py-3">No eligible collateral found.</td></tr>
                }
              }
            </tbody>
          </table>
        </div>
        @if (!loadingEligible()) {
          <div class="d-flex justify-content-between align-items-center mt-2 small text-body-secondary">
            <span>Page {{ eligiblePage() + 1 }} ({{ eligibleTotal() }} total)</span>
            <div>
              <button type="button" class="btn btn-sm btn-outline-secondary me-1" [disabled]="eligiblePage() === 0" (click)="setEligiblePage(eligiblePage() - 1)">Prev</button>
              <button type="button" class="btn btn-sm btn-outline-secondary" [disabled]="eligiblePage() >= eligibleTotalPages() - 1" (click)="setEligiblePage(eligiblePage() + 1)">Next</button>
            </div>
          </div>
        }
      </section>

      <!-- Monthly calendar with dates -->
      <section id="auctions-calendar" class="glass-card p-4 mb-4" aria-label="Auctions calendar">
        <h2 class="h5 mb-3 fw-semibold">Monthly calendar</h2>
        <div class="calendar-month-nav d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
          <button type="button" class="btn btn-outline-primary btn-sm" (click)="prevMonth()" aria-label="Previous month">
            ← Previous month
          </button>
          <div class="calendar-month-title text-center px-3 py-2 rounded">
            <strong>{{ calendarMonthLabel() }}</strong>
          </div>
          <button type="button" class="btn btn-outline-primary btn-sm" (click)="nextMonth()" aria-label="Next month">
            Next month →
          </button>
        </div>
        @if (loadingAuctions()) {
          <div class="py-3 text-center text-muted small"><span class="spinner-border spinner-border-sm me-2"></span>Loading calendar…</div>
        } @else if (auctionError()) {
          <div class="py-3 text-center">
            <p class="text-danger small mb-2">{{ auctionError() }}</p>
            <button type="button" class="btn btn-sm btn-outline-primary" (click)="loadAuctionsForMonth()">Retry</button>
          </div>
        } @else {
          <div class="calendar-table-wrap">
            <table class="calendar-table" role="grid" [attr.aria-label]="'Calendar ' + calendarMonthLabel()">
              <thead>
                <tr>
                  
@for (w of weekdays; track w) {
  <th scope="col" class="calendar-th">{{ w }}</th>
}

                </tr>
              </thead>
              <tbody>
                @for (row of calendarRows(); track $index) {
                  <tr>
                    @for (cell of row; track cell.dateKey) {
                      <td
                        class="calendar-td"
                        [class.calendar-td-other]="!cell.isCurrentMonth"
                        [class.calendar-td-current]="cell.isCurrentMonth"
                        (click)="onDayClick(cell)"
                        role="gridcell"
                      >
                        <span class="calendar-day-num">{{ cell.date.getDate() }}</span>
                        <div class="calendar-day-auctions">
                          @for (a of cell.auctions; track $index) {
                            <button type="button" class="btn btn-sm calendar-auction-btn" (click)="openViewAuction(a); $event.stopPropagation()">
                              #{{ a.auctionId }} {{ a.status }}
                            </button>
                          }
                        </div>
                      </td>
                    }
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    </div>

    <!-- View auction modal -->
    @if (viewAuction()) {
      <div class="modal-backdrop" (click)="closeViewAuction()"></div>
      <div class="modal-dialog-open">
        <div class="glass-card p-4">
          <h4 class="h6 mb-3">Auction #{{ viewAuction()?.auctionId }}</h4>
          @if (viewAuctionDetail()) {
            <dl class="small mb-0">
              <dt>Status</dt><dd><span class="badge" [class.bg-success]="viewAuctionDetail()?.status === 'scheduled'" [class.bg-warning]="viewAuctionDetail()?.status === 'live'" [class.bg-secondary]="viewAuctionDetail()?.status === 'completed' || viewAuctionDetail()?.status === 'canceled'">{{ viewAuctionDetail()?.status }}</span></dd>
              <dt>Collateral ID</dt><dd>{{ viewAuctionDetail()?.collateral?.collateralId ?? viewAuctionDetail()?.collateralId ?? '—' }}</dd>
              <dt>Min bid</dt><dd>{{ viewAuctionDetail()?.minBidValue != null ? (viewAuctionDetail()?.minBidValue | number:'1.2-2') : '—' }}</dd>
              <dt>Start</dt><dd>{{ viewAuctionDetail()?.startingTime ? (viewAuctionDetail()?.startingTime | date:'short') : '—' }}</dd>
              <dt>End</dt><dd>{{ viewAuctionDetail()?.endingTime ? (viewAuctionDetail()?.endingTime | date:'short') : '—' }}</dd>
            </dl>
          } @else {
            <p class="small text-muted">Loading…</p>
          }
          <div class="mt-3">
            <button type="button" class="btn btn-sm btn-secondary" (click)="closeViewAuction()">Close</button>
          </div>
        </div>
      </div>
    }

    <!-- Schedule auction modal -->
    @if (showScheduleModal()) {
      <div class="modal-backdrop" (click)="closeScheduleModal()"></div>
      <div class="modal-dialog-open">
        <div class="glass-card p-4">
          <h4 class="h6 mb-3">Schedule new auction</h4>
          @if (selectedCollateral(); as col) {
            <p class="small text-muted">Collateral: #{{ col.collateralId }} ({{ formatType(col.collateralType) }})</p>
          }
          <form (ngSubmit)="submitSchedule()" class="small">
            <div class="mb-2">
              <label class="form-label">Min bid value</label>
              <input type="number" step="0.01" class="form-control form-control-sm" [(ngModel)]="scheduleForm.minBidValue" name="minBidValue" required />
            </div>
            <div class="mb-2">
              <label class="form-label">Start (date & time)</label>
              <input type="datetime-local" class="form-control form-control-sm" [(ngModel)]="scheduleForm.startingTime" name="startingTime" required />
            </div>
            <div class="mb-2">
              <label class="form-label">End (date & time)</label>
              <input type="datetime-local" class="form-control form-control-sm" [(ngModel)]="scheduleForm.endingTime" name="endingTime" required />
            </div>
            @if (scheduleError()) {
              <div class="alert alert-danger small">{{ scheduleError() }}</div>
            }
            <div class="d-flex gap-2 mt-3">
              <button type="submit" class="btn btn-sm btn-primary" [disabled]="scheduling()">Schedule</button>
              <button type="button" class="btn btn-sm btn-secondary" (click)="closeScheduleModal()">Cancel</button>
            </div>
          </form>
        </div>
      </div>
    }

    <!-- Toast: select collateral first -->
    @if (showSelectCollateralMessage()) {
      <div class="toast-message">
        <span>Select a collateral from the table above first.</span>
        <button type="button" class="btn btn-sm btn-link" (click)="showSelectCollateralMessage.set(false)">Dismiss</button>
      </div>
    }
  `,
  styles: [
    `
      .auctions-page { color: var(--color-text); }
      .calendar-month-title { font-size: 1.25rem; color: var(--color-text); }
      .calendar-month-title strong { font-weight: 600; }
      .calendar-table-wrap { overflow-x: auto; }
      .calendar-table { width: 100%; border-collapse: collapse; table-layout: fixed; }
      .calendar-table th, .calendar-table td { border: 1px solid var(--color-border, #dee2e6); padding: 0.5rem; vertical-align: top; min-width: 2.5rem; }
      .calendar-th { font-weight: 600; font-size: 0.8rem; text-align: center; color: var(--color-text-muted); background: var(--color-neutral-100, #f5f5f4); }
      .calendar-td { cursor: pointer; min-height: 5rem; }
      .calendar-td:hover { background: var(--color-primary-50, #e6f7f5); }
      .calendar-td-current { background: var(--color-bg-elevated, #fff); color: var(--color-text); }
      .calendar-td-other { background: var(--color-neutral-100, #f5f5f4); color: var(--color-text-muted); opacity: 0.85; }
      .calendar-day-num { display: block; font-weight: 700; font-size: 1rem; margin-bottom: 0.25rem; }
      .calendar-day-auctions { display: flex; flex-wrap: wrap; gap: 0.25rem; }
      .calendar-auction-btn { font-size: 0.7rem; padding: 0.15rem 0.4rem; }
      .modal-backdrop { position: fixed; inset: 0; background: rgba(0,0,0,0.45); z-index: 1040; }
      .modal-dialog-open { position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%); z-index: 1050; min-width: 320px; max-width: 90vw; }
      .modal-dialog-open .glass-card { background: var(--color-bg-elevated); border: 1px solid var(--color-border); box-shadow: var(--glass-shadow); }
      .toast-message { position: fixed; bottom: 1rem; left: 50%; transform: translateX(-50%); z-index: 1060; padding: 0.75rem 1rem; background: var(--glass-bg); border: 1px solid var(--glass-border); border-radius: var(--radius-lg); box-shadow: var(--glass-shadow); display: flex; align-items: center; gap: 0.5rem; color: var(--color-text); }
    `,
  ],
})
export class AuctionsPageComponent implements OnInit {
  private bank = inject(BankService);

  readonly weekdays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

  // Eligible collaterals
  eligibleList = signal<CollateralListItem[]>([]);
  eligibleTotal = signal(0);
  eligiblePage = signal(0);
  eligiblePageSize = 10;
  loadingEligible = signal(false);
  eligibleError = signal<string | null>(null);
  filterType = signal('');
  searchId = signal('');
  selectedCollateral = signal<CollateralListItem | null>(null);

  filteredEligible = computed(() => {
    const list = this.eligibleList();
    const type = this.filterType().toLowerCase();
    const id = this.searchId().trim();
    if (!type && !id) return list;
    return list.filter((r) => {
      if (type && (r.collateralType ?? '').toLowerCase() !== type) return false;
      if (id) {
        const n = Number(id);
        if (Number.isFinite(n) && r.collateralId !== n) return false;
      }
      return true;
    });
  });

  // Keep them as arrow functions to preserve `this` if you ever need it
trackByRow = (index: number, row: CalendarCell[]) =>
  row?.[0]?.dateKey ?? index;

trackByCell = (_: number, cell: CalendarCell) =>
  cell.dateKey;

trackByAuction = (index: number, a: AuctionListItem) =>
  a?.auctionId ?? index;

  eligibleTotalPages = computed(() => Math.max(1, Math.ceil(this.eligibleTotal() / this.eligiblePageSize)));

  // Calendar
  calendarYear = signal(new Date().getFullYear());
  calendarMonth = signal(new Date().getMonth());
  auctionsForMonth = signal<AuctionListItem[]>([]);
  loadingAuctions = signal(false);
  auctionError = signal<string | null>(null);
  private readonly requestTimeoutMs = 20000;

  calendarMonthLabel = computed(() => {
    const d = new Date(this.calendarYear(), this.calendarMonth(), 1);
    return d.toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
  });

  calendarRows = computed((): CalendarCell[][] => {
    const year = this.calendarYear();
    const month = this.calendarMonth();
    const auctions = this.auctionsForMonth();
    // Group auctions by local date (YYYY-MM-DD) so they match calendar cells
    const byDate = new Map<string, AuctionListItem[]>();
    for (const a of auctions) {
      const t = a.startingTime;
      if (!t) continue;
      const d = new Date(t);
      const key = dateKey(d);
      if (!byDate.has(key)) byDate.set(key, []);
      byDate.get(key)!.push(a);
    }
    // First day of month: 0=Sun, 1=Mon, ... 6=Sat
    const first = new Date(year, month, 1);
    const last = new Date(year, month + 1, 0);
    const startDow = first.getDay();
    const daysInMonth = last.getDate();
    const cells: CalendarCell[] = [];
    // Leading padding: days from previous month so that 1st falls on correct weekday
    for (let i = 0; i < startDow; i++) {
      const dayNum = 1 - startDow + i; // 0 = last day of prev month, -1 = second-last, etc.
      const d = new Date(year, month, dayNum);
      const key = dateKey(d);
      cells.push({ date: d, dateKey: key, isCurrentMonth: false, auctions: byDate.get(key) ?? [] });
    }
    // Current month days 1..daysInMonth
    for (let day = 1; day <= daysInMonth; day++) {
      const d = new Date(year, month, day);
      const key = dateKey(d);
      cells.push({ date: d, dateKey: key, isCurrentMonth: true, auctions: byDate.get(key) ?? [] });
    }
    // Trailing padding: complete the last row (multiple of 7), min 5 full weeks
    const totalSoFar = cells.length;
    const remainder = totalSoFar % 7;
    const pad = remainder === 0 ? 0 : 7 - remainder;
    const minCells = 35; // 5 weeks
    const totalCells = Math.max(minCells, totalSoFar + pad);
    const remaining = totalCells - totalSoFar;
    for (let i = 0; i < remaining; i++) {
      const d = new Date(year, month + 1, i + 1);
      const key = dateKey(d);
      cells.push({ date: d, dateKey: key, isCurrentMonth: false, auctions: byDate.get(key) ?? [] });
    }
    // Slice into rows of 7
    const rows: CalendarCell[][] = [];
    for (let r = 0; r < cells.length / 7; r++) {
      rows.push(cells.slice(r * 7, (r + 1) * 7));
    }
    return rows;
  });

  // Modals
  viewAuction = signal<AuctionListItem | null>(null);
  viewAuctionDetail = signal<AuctionListItem | null>(null);
  showScheduleModal = signal(false);
  scheduleForm = { minBidValue: 0, startingTime: '', endingTime: '' };
  scheduling = signal(false);
  scheduleError = signal<string | null>(null);
  scheduleModalDate = signal<Date | null>(null);
  showSelectCollateralMessage = signal(false);

  ngOnInit(): void {
    this.loadEligible();
    this.loadAuctionsForMonth();
  }

  loadEligible(): void {
    this.loadingEligible.set(true);
    this.eligibleError.set(null);
    this.bank.getAuctionEligibleCollaterals(this.eligiblePage(), this.eligiblePageSize).pipe(
      timeout(this.requestTimeoutMs),
      catchError((err) => {
        const msg = err?.name === 'TimeoutError' ? 'Request timed out. Check that the backend is running.' : (err?.message ?? 'Failed to load eligible collateral');
        return of({ content: [], totalElements: 0, _error: msg });
      }),
      finalize(() => this.loadingEligible.set(false)),
    ).subscribe({
      next: (res: { content?: CollateralListItem[]; totalElements?: number; _error?: string } | null) => {
        const data = res ?? { content: [], totalElements: 0 };
        if (data._error) {
          this.eligibleError.set(data._error);
          this.eligibleList.set([]);
          this.eligibleTotal.set(0);
        } else {
          this.eligibleList.set(data.content ?? []);
          this.eligibleTotal.set(data.totalElements ?? 0);
        }
      },
      error: (err) => {
        this.eligibleError.set(err?.message ?? 'Failed to load eligible collateral');
        this.eligibleList.set([]);
        this.eligibleTotal.set(0);
      },
    });
  }

  resetEligibleFilters(): void {
    this.filterType.set('');
    this.searchId.set('');
    this.eligiblePage.set(0);
    this.loadEligible();
  }

  setEligiblePage(p: number): void {
    this.eligiblePage.set(p);
    this.loadEligible();
  }

  selectCollateral(row: CollateralListItem): void {
    this.selectedCollateral.set(this.selectedCollateral()?.collateralId === row.collateralId ? null : row);
  }

  prevMonth(): void {
    let m = this.calendarMonth();
    let y = this.calendarYear();
    if (m === 0) { m = 11; y--; } else m--;
    this.calendarMonth.set(m);
    this.calendarYear.set(y);
    this.loadAuctionsForMonth();
  }

  nextMonth(): void {
    let m = this.calendarMonth();
    let y = this.calendarYear();
    if (m === 11) { m = 0; y++; } else m++;
    this.calendarMonth.set(m);
    this.calendarYear.set(y);
    this.loadAuctionsForMonth();
  }

  loadAuctionsForMonth(): void {
    this.loadingAuctions.set(true);
    this.auctionError.set(null);
    const y = this.calendarYear();
    const m = this.calendarMonth();
    const first = new Date(y, m, 1);
    const last = new Date(y, m + 1, 0, 23, 59, 59);
    const fromStr = first.toISOString();
    const toStr = last.toISOString();
    this.bank.getAuctions({ from: fromStr, to: toStr, page: 0, size: 200 }).pipe(
      timeout(this.requestTimeoutMs),
      catchError((err) => {
        const msg = err?.name === 'TimeoutError' ? 'Request timed out. Check that the backend is running and reachable.' : (err?.message ?? 'Failed to load auctions');
        return of({ content: [], _error: msg });
      }),
      finalize(() => this.loadingAuctions.set(false)),
    ).subscribe({
      next: (res: { content?: AuctionListItem[]; _error?: string } | null) => {
        const data = res ?? { content: [] };
        if (data._error) {
          this.auctionError.set(data._error);
          this.auctionsForMonth.set([]);
        } else {
          this.auctionsForMonth.set(data.content ?? []);
        }
      },
      error: (err) => {
        this.auctionError.set(err?.message ?? 'Failed to load auctions');
        this.auctionsForMonth.set([]);
      },
    });
  }

  onDayClick(cell: CalendarCell): void {
    if (cell.auctions.length > 0) return;
    if (!this.selectedCollateral()) {
      this.showSelectCollateralMessage.set(true);
      return;
    }
    this.scheduleModalDate.set(cell.date);
    this.initScheduleForm(cell.date);
    this.showScheduleModal.set(true);
  }

  openViewAuction(a: AuctionListItem): void {
    this.viewAuction.set(a);
    this.viewAuctionDetail.set(null);
    const id = a.auctionId;
    if (id != null) {
      this.bank.getAuctionById(id).subscribe({
        next: (detail) => this.viewAuctionDetail.set(detail),
        error: () => this.viewAuctionDetail.set(a),
      });
    } else {
      this.viewAuctionDetail.set(a);
    }
  }

  closeViewAuction(): void {
    this.viewAuction.set(null);
    this.viewAuctionDetail.set(null);
  }

  initScheduleForm(day: Date): void {
    const start = new Date(day);
    start.setHours(10, 0, 0, 0);
    const end = new Date(day);
    end.setHours(18, 0, 0, 0);
    this.scheduleForm.minBidValue = 0;
    this.scheduleForm.startingTime = toDatetimeLocal(start);
    this.scheduleForm.endingTime = toDatetimeLocal(end);
    this.scheduleError.set(null);
  }

  openScheduleModalForDay(day: Date): void {
    if (!this.selectedCollateral()) {
      this.showSelectCollateralMessage.set(true);
      return;
    }
    this.scheduleModalDate.set(day);
    this.initScheduleForm(day);
    this.showScheduleModal.set(true);
  }

  closeScheduleModal(): void {
    this.showScheduleModal.set(false);
    this.scheduleError.set(null);
  }

  submitSchedule(): void {
    const col = this.selectedCollateral();
    if (!col) return;
    this.scheduleError.set(null);
    this.scheduling.set(true);
    const start = this.scheduleForm.startingTime ? new Date(this.scheduleForm.startingTime) : new Date();
    const end = this.scheduleForm.endingTime ? new Date(this.scheduleForm.endingTime) : new Date();
    const body: ScheduleAuctionRequest = {
      collateralId: col.collateralId,
      minBidValue: this.scheduleForm.minBidValue,
      startingTime: start.toISOString(),
      endingTime: end.toISOString(),
      status: 'scheduled',
    };
    this.bank.scheduleAuction(body).subscribe({
      next: () => {
        this.scheduling.set(false);
        this.closeScheduleModal();
        this.loadAuctionsForMonth();
      },
      error: (err) => {
        this.scheduleError.set(err?.message ?? 'Failed to schedule');
        this.scheduling.set(false);
      },
    });
  }

  formatType(t?: string): string {
    if (!t) return '—';
    const v = (t as string).toLowerCase();
    if (v === 'property') return 'Property';
    if (v === 'auto') return 'Auto';
    if (v === 'jewellery') return 'Jewellery';
    if (v === 'securities') return 'Securities';
    return t;
  }
}

function dateKey(d: Date): string {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function toDatetimeLocal(d: Date): string {
  const y = d.getFullYear();
  const mo = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const h = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${y}-${mo}-${day}T${h}:${min}`;
}
