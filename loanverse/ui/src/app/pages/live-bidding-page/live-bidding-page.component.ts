import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe, UpperCasePipe } from '@angular/common';
import { CustomerService } from '../../services/customer.service';
import { ToastService } from '../../services/toast.service';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import { LiveBiddingStatusDto } from '../../models/customer.model';
import { LucideAngularModule } from 'lucide-angular';
import { Subject, interval, switchMap, takeUntil } from 'rxjs';

@Component({
  selector: 'app-live-bidding-page',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, PageHeaderComponent, DatePipe, DecimalPipe, UpperCasePipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header
        title="Live Bidding – Auction #{{ auctionId() }}"
        [backLink]="'/cust/auctions'"
      />

      @if (loading()) {
        <div class="glass-card p-4 text-center text-muted">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading…
        </div>
      } @else if (error()) {
        <div class="glass-card p-4 text-center text-danger">
          {{ error() }}
        </div>
      } @else if (status()) {
        <div class="glass-card p-4 mb-4">
          <div class="d-flex flex-wrap gap-3 align-items-center mb-3">
            <span class="badge fs-6" [class.bg-success]="status()?.status === 'live'" [class.bg-secondary]="status()?.status !== 'live'">
              {{ status()?.status | uppercase }}
            </span>
            @if (status()?.endingTime) {
              <span class="text-muted">Ends: {{ status()?.endingTime | date:'medium' }}</span>
            }
          </div>
          <div class="mb-3">
            <span class="text-muted">Minimum bid:</span>
            <strong class="ms-2">{{ status()?.minBidValue | number:'1.2-2' }}</strong>
          </div>
          <div class="mb-3 p-3 rounded bg-light">
            <span class="text-muted d-block small">Current highest bid</span>
            <span class="fs-4 fw-bold">
              {{ (status()?.currentHighestBid ?? 0) | number:'1.2-2' }}
            </span>
          </div>
          @if (!status()?.applicationApproved) {
            <p class="text-warning mb-0">You need an approved application for this auction to place bids.</p>
          } @else if (status()?.status !== 'live') {
            <p class="text-muted mb-0">Bidding is only allowed when the auction is live (status is updated by the system).</p>
          }
        </div>

        @if (status()?.canBid) {
          <div class="glass-card p-4">
            <h3 class="h6 mb-3">Place bid</h3>
            <p class="small text-muted mb-3">Your bid must be higher than the current highest.</p>
            <div class="mb-3">
              <label class="form-label">Bid amount</label>
              <input
                type="number"
                class="form-control"
                step="0.01"
                min="0"
                [value]="bidAmount()"
                (input)="setBidAmount($any($event.target).value)"
                placeholder="Enter amount"
              />
            </div>
            <button
              type="button"
              class="btn btn-primary"
              [disabled]="bidSaving() || !validBidAmount()"
              (click)="submitBid()"
            >
              @if (bidSaving()) {
                <span class="spinner-border spinner-border-sm me-1" role="status"></span>
              }
              Place bid
            </button>
          </div>
        }
      }
    </div>
  `,
  styles: [`
    .bg-light { background: var(--color-neutral-50); }
    [data-theme='dark'] .bg-light { background: var(--color-neutral-200); }
  `],
})
export class LiveBiddingPageComponent implements OnInit, OnDestroy {
  private route = inject(ActivatedRoute);
  private customer = inject(CustomerService);
  private toast = inject(ToastService);
  private destroy$ = new Subject<void>();

  auctionId = signal<number | null>(null);
  status = signal<LiveBiddingStatusDto | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);

  bidAmount = signal('');
  bidSaving = signal(false);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('auctionId');
    const num = id ? parseInt(id, 10) : NaN;
    if (isNaN(num)) {
      this.error.set('Invalid auction');
      this.loading.set(false);
      return;
    }
    this.auctionId.set(num);
    this.refreshStatus();
    interval(3000)
      .pipe(
        takeUntil(this.destroy$),
        switchMap(() => this.customer.getLiveBiddingStatus(num))
      )
      .subscribe({
        next: (s) => this.status.set(s),
        error: () => {},
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private refreshStatus(): void {
    const id = this.auctionId();
    if (id == null) return;
    this.loading.set(true);
    this.error.set(null);
    this.customer.getLiveBiddingStatus(id).subscribe({
      next: (s) => {
        this.status.set(s);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.message || 'Failed to load live status');
        this.loading.set(false);
      },
    });
  }

  validBidAmount(): boolean {
    const n = parseFloat(this.bidAmount());
    const st = this.status();
    const min = st?.minBidValue ?? 0;
    const current = st?.currentHighestBid ?? min;
    return !isNaN(n) && n > 0 && n > current && n >= min;
  }

  setBidAmount(v: string): void {
    this.bidAmount.set(v);
  }

  submitBid(): void {
    const id = this.auctionId();
    if (id == null) return;
    const amt = parseFloat(this.bidAmount());
    if (isNaN(amt) || amt <= 0 || !this.validBidAmount()) return;
    this.bidSaving.set(true);
    this.customer.placeBidLive(id, amt).subscribe({
      next: () => {
        this.toast.show('success', 'Bid placed. You are the current highest.');
        this.bidAmount.set('');
        this.refreshStatus();
        this.bidSaving.set(false);
      },
      error: (err) => {
        this.toast.show('error', err?.message || 'Failed to place bid.');
        this.bidSaving.set(false);
      },
    });
  }
}
