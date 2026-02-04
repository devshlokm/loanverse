import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { ToastService } from '../../services/toast.service';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import {
  OpenAuctionItem,
  MyAuctionApplicationItem,
  ApplyAuctionRequestDto,
} from '../../models/customer.model';
import { LucideAngularModule } from 'lucide-angular';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-customer-auctions-dashboard',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, PageHeaderComponent, DatePipe, DecimalPipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header title="Auctions Dashboard" [backLink]="'/cust/dashboard'" />

      <!-- Card 1: Auctions open for application -->
      <div class="glass-card p-4 mb-4">
        <h3 class="h6 mb-3 fw-semibold">Auctions open for application</h3>
        <p class="small text-muted mb-3">Apply to participate in an auction. Once approved, you can place bids when the auction is live.</p>
        @if (openLoading()) {
          <div class="py-3 text-center text-muted small">
            <span class="spinner-border spinner-border-sm me-2" role="status"></span>
            Loading…
          </div>
        } @else if (openAuctions().length === 0) {
          <div class="py-3 text-center text-muted small">No auctions open for application at the moment.</div>
        } @else {
          <div class="list-group list-group-flush">
            @for (a of openAuctions(); track a.auctionId) {
              <div class="list-group-item d-flex align-items-center justify-content-between flex-wrap gap-2 bg-transparent border-bottom">
                <div>
                  <span class="fw-semibold">Auction #{{ a.auctionId }}</span>
                  <span class="badge ms-2" [class.bg-success]="a.status === 'live'" [class.bg-secondary]="a.status === 'scheduled'">{{ a.status }}</span>
                  @if (a.minBidValue != null) {
                    <span class="text-muted small ms-2">Min bid: {{ a.minBidValue | number:'1.2-2' }}</span>
                  }
                  @if (a.startingTime) {
                    <span class="text-muted small ms-2">Starts: {{ a.startingTime | date:'short' }}</span>
                  }
                </div>
                <button type="button" class="btn btn-sm btn-primary" (click)="openApplyModal(a)">Apply</button>
              </div>
            }
          </div>
        }
      </div>

      <!-- Card 2: My auctions (applications + status, Bid when live & accepted) -->
      <div class="glass-card p-4 mb-4">
        <h3 class="h6 mb-3 fw-semibold">My auctions</h3>
        <p class="small text-muted mb-3">Your auction applications and their status. You can place a bid when the auction is live and your application is accepted.</p>
        @if (myLoading()) {
          <div class="py-3 text-center text-muted small">
            <span class="spinner-border spinner-border-sm me-2" role="status"></span>
            Loading…
          </div>
        } @else if (myApplications().length === 0) {
          <div class="py-3 text-center text-muted small">You have not applied to any auctions yet.</div>
        } @else {
          <div class="list-group list-group-flush">
            @for (app of myApplications(); track app.auctionApplicationId) {
              <div class="list-group-item d-flex align-items-center justify-content-between flex-wrap gap-2 bg-transparent border-bottom">
                <div>
                  <span class="fw-semibold">Application #{{ app.auctionApplicationId }}</span>
                  <span class="badge ms-2" [class.bg-warning]="app.status === 'under_review'" [class.bg-success]="app.status === 'approved'" [class.bg-danger]="app.status === 'rejected'" [class.bg-secondary]="app.status === 'incomplete'">{{ app.status }}</span>
                  @if (app.auction) {
                    <span class="text-muted small ms-2">Auction #{{ app.auction.auctionId ?? app.auctionId }}</span>
                    <span class="badge ms-1" [class.bg-success]="app.auction.status === 'live'" [class.bg-secondary]="app.auction.status !== 'live'">{{ app.auction.status }}</span>
                  }
                </div>
                @if (canBid(app)) {
                  <a [routerLink]="['/cust/auctions', app.auction?.auctionId ?? app.auctionId, 'live']" class="btn btn-sm btn-primary me-1">Live bidding</a>
                  <button type="button" class="btn btn-sm btn-outline-primary" (click)="openBidModal(app)">Bid (modal)</button>
                }
              </div>
            }
          </div>
        }
      </div>
    </div>

    <!-- Apply modal -->
    @if (applyAuction(); as selected) {
      <div class="modal-backdrop" (click)="closeApplyModal()"></div>
      <div class="modal-dialog-wrapper">
        <div class="modal-content glass-card">
          <div class="modal-header border-0 pb-0">
            <h4 class="h6 mb-0">Apply for Auction #{{ selected.auctionId }}</h4>
            <button type="button" class="btn-close" (click)="closeApplyModal()" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <label class="form-label">Net worth certificate document reference</label>
              <input type="text" class="form-control" [value]="applyForm().netWorthCertificateDocument" (input)="updateApplyForm('netWorthCertificateDocument', $any($event.target).value)" placeholder="Document ID or reference" />
            </div>
            <div class="mb-3">
              <label class="form-label">Identity proof document reference</label>
              <input type="text" class="form-control" [value]="applyForm().identityProofDocument" (input)="updateApplyForm('identityProofDocument', $any($event.target).value)" placeholder="Document ID or reference" />
            </div>
            <div class="form-check mb-3">
              <input type="checkbox" class="form-check-input" id="applyTerms" [checked]="applyForm().termsAndCondition" (change)="updateApplyForm('termsAndCondition', $any($event.target).checked)" />
              <label class="form-check-label" for="applyTerms">I accept the terms and conditions</label>
            </div>
          </div>
          <div class="modal-footer border-0 pt-0">
            <button type="button" class="btn btn-secondary" (click)="closeApplyModal()">Cancel</button>
            <button type="button" class="btn btn-primary" [disabled]="applySaving() || !applyForm().termsAndCondition || !(applyForm().netWorthCertificateDocument || '').trim() || !(applyForm().identityProofDocument || '').trim()" (click)="submitApply()">
              @if (applySaving()) {
                <span class="spinner-border spinner-border-sm me-1" role="status"></span>
              }
              Save
            </button>
          </div>
        </div>
      </div>
    }

    <!-- Bid modal -->
    @if (bidApplication(); as app) {
      <div class="modal-backdrop" (click)="closeBidModal()"></div>
      <div class="modal-dialog-wrapper">
        <div class="modal-content glass-card">
          <div class="modal-header border-0 pb-0">
            <h4 class="h6 mb-0">Place bid – Auction #{{ app.auction?.auctionId ?? app.auctionId }}</h4>
            <button type="button" class="btn-close" (click)="closeBidModal()" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            @if (app.auction?.minBidValue != null) {
              <p class="small text-muted">Minimum bid: {{ app.auction?.minBidValue | number:'1.2-2' }}</p>
            }
            <div class="mb-3">
              <label class="form-label">Bid amount</label>
              <input type="number" class="form-control" step="0.01" min="0" [value]="bidAmount()" (input)="setBidAmount($any($event.target).value)" placeholder="Enter amount" />
            </div>
          </div>
          <div class="modal-footer border-0 pt-0">
            <button type="button" class="btn btn-secondary" (click)="closeBidModal()">Cancel</button>
            <button type="button" class="btn btn-primary" [disabled]="bidSaving() || !validBidAmount()" (click)="submitBid()">
              @if (bidSaving()) {
                <span class="spinner-border spinner-border-sm me-1" role="status"></span>
              }
              Place bid
            </button>
          </div>
        </div>
      </div>
    }
  `,
  styles: [`
    .list-group-item { padding: 0.75rem 0; }
    .modal-backdrop {
      position: fixed;
      inset: 0;
      background: rgba(0,0,0,0.4);
      z-index: 1040;
    }
    .modal-dialog-wrapper {
      position: fixed;
      inset: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1050;
      padding: 1rem;
    }
    .modal-dialog-wrapper .modal-content {
      max-width: 420px;
      width: 100%;
      max-height: 90vh;
      overflow: auto;
    }
  `],
})
export class CustomerAuctionsDashboardComponent implements OnInit {
  private customer = inject(CustomerService);
  private toast = inject(ToastService);

  openAuctions = signal<OpenAuctionItem[]>([]);
  openLoading = signal(false);
  myApplications = signal<MyAuctionApplicationItem[]>([]);
  myLoading = signal(false);

  applyAuction = signal<OpenAuctionItem | null>(null);
  applyForm = signal<Omit<ApplyAuctionRequestDto, 'auctionId'>>({
    netWorthCertificateDocument: '',
    identityProofDocument: '',
    termsAndCondition: false,
  });
  applySaving = signal(false);

  bidApplication = signal<MyAuctionApplicationItem | null>(null);
  bidAmount = signal<string>('');
  bidSaving = signal(false);

  canBid = (app: MyAuctionApplicationItem): boolean => {
    return app.status === 'approved' && app.auction?.status === 'live';
  };

  validBidAmount = (): boolean => {
    const n = parseFloat(this.bidAmount());
    const app = this.bidApplication();
    const min = app?.auction?.minBidValue;
    return !isNaN(n) && n > 0 && (min == null || n >= min);
  };

  ngOnInit(): void {
    this.loadOpenAuctions();
    this.loadMyAuctions();
  }

  private loadOpenAuctions(): void {
    this.openLoading.set(true);
    this.customer.getOpenAuctions({ page: 0, size: 50 }).pipe(
      finalize(() => this.openLoading.set(false))
    ).subscribe({
      next: (res) => this.openAuctions.set(res.content ?? []),
      error: () => this.openAuctions.set([]),
    });
  }

  private loadMyAuctions(): void {
    this.myLoading.set(true);
    this.customer.getMyAuctionApplications({ page: 0, size: 50 }).pipe(
      finalize(() => this.myLoading.set(false))
    ).subscribe({
      next: (res) => this.myApplications.set(res.content ?? []),
      error: () => this.myApplications.set([]),
    });
  }

  openApplyModal(a: OpenAuctionItem): void {
    this.applyAuction.set(a);
    this.applyForm.set({
      netWorthCertificateDocument: '',
      identityProofDocument: '',
      termsAndCondition: false,
    });
  }

  closeApplyModal(): void {
    this.applyAuction.set(null);
  }

  updateApplyForm<K extends keyof Omit<ApplyAuctionRequestDto, 'auctionId'>>(key: K, value: ApplyAuctionRequestDto[K]): void {
    this.applyForm.update((f) => ({ ...f, [key]: value }));
  }

  submitApply(): void {
    const a = this.applyAuction();
    const form = this.applyForm();
    if (!a?.auctionId || !form.netWorthCertificateDocument?.trim() || !form.identityProofDocument?.trim() || !form.termsAndCondition) return;
    const body: ApplyAuctionRequestDto = {
      auctionId: a.auctionId,
      netWorthCertificateDocument: form.netWorthCertificateDocument.trim(),
      identityProofDocument: form.identityProofDocument.trim(),
      termsAndCondition: form.termsAndCondition,
    };
    this.applySaving.set(true);
    this.customer.applyAuction(body).pipe(
      finalize(() => this.applySaving.set(false))
    ).subscribe({
      next: (id) => {
        this.toast.show('success', `Application submitted. Application #${id} is under review.`);
        this.closeApplyModal();
        this.loadMyAuctions();
      },
      error: () => this.toast.show('error', 'Failed to submit application.'),
    });
  }

  openBidModal(app: MyAuctionApplicationItem): void {
    this.bidApplication.set(app);
    this.bidAmount.set(app.auction?.minBidValue != null ? String(app.auction.minBidValue) : '');
  }

  closeBidModal(): void {
    this.bidApplication.set(null);
    this.bidAmount.set('');
  }

  setBidAmount(v: string): void {
    this.bidAmount.set(v);
  }

  submitBid(): void {
    const app = this.bidApplication();
    const auctionId = app?.auction?.auctionId ?? app?.auctionId;
    if (auctionId == null) return;
    const amt = parseFloat(this.bidAmount());
    if (isNaN(amt) || amt <= 0) return;
    this.bidSaving.set(true);
    this.customer.placeBid(auctionId, amt).pipe(
      finalize(() => this.bidSaving.set(false))
    ).subscribe({
      next: () => {
        this.toast.show('success', 'Bid placed successfully.');
        this.closeBidModal();
      },
      error: () => this.toast.show('error', 'Failed to place bid.'),
    });
  }
}
