import { Component, input, signal, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import { AuctionTaskData, Task } from '../../models/bank.model';

@Component({
  selector: 'app-auction-task-view',
  standalone: true,
  imports: [DatePipe, DecimalPipe],
  template: `
    <div class="auction-task card border rounded-3 overflow-hidden">
      <div class="card-body p-0">
        <ul class="nav nav-tabs nav-fill border-bottom">
          <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="activeTab() === 'application'" (click)="activeTab.set('application')">Application</button>
          </li>
          <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="activeTab() === 'auction'" (click)="activeTab.set('auction')">Auction</button>
          </li>
          <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="activeTab() === 'documents'" (click)="activeTab.set('documents')">Documents</button>
          </li>
        </ul>

        <div class="tab-content p-4">
          @if (activeTab() === 'application') {
            <div class="tab-pane-content">
              @if (data().auction_application; as aa) {
                <dl class="row mb-0">
                  <dt class="col-sm-3">Application ID</dt>
                  <dd class="col-sm-9">{{ aa.auctionApplicationId }}</dd>
                  <dt class="col-sm-3">Status</dt>
                  <dd class="col-sm-9">{{ aa.status }}</dd>
                  <dt class="col-sm-3">Created</dt>
                  <dd class="col-sm-9">{{ aa.createdAt | date:'medium' }}</dd>
                </dl>
              }
            </div>
          }
          @if (activeTab() === 'auction') {
            <div class="tab-pane-content">
              @if (data().auction; as a) {
                <dl class="row mb-0">
                  <dt class="col-sm-3">Auction ID</dt>
                  <dd class="col-sm-9">{{ a.auctionId }}</dd>
                  <dt class="col-sm-3">Status</dt>
                  <dd class="col-sm-9">{{ a.status }}</dd>
                  <dt class="col-sm-3">Start</dt>
                  <dd class="col-sm-9">{{ a.startingTime | date:'medium' }}</dd>
                  <dt class="col-sm-3">End</dt>
                  <dd class="col-sm-9">{{ a.endingTime | date:'medium' }}</dd>
                </dl>
              }
            </div>
          }
          @if (activeTab() === 'documents') {
            <div class="tab-pane-content">
              @if (data().auction_application; as aa) {
                <ul class="list-unstyled mb-0">
                  @if (aa.netWorthCertificateDocument; as oid) {
                    <li class="mb-2">
                      <span class="me-2">Net worth certificate:</span>
                      <a (click)="download(oid)" class="link-primary cursor-pointer">Download</a>
                    </li>
                  }
                  @if (aa.identityProofDocument; as oid) {
                    <li class="mb-2">
                      <span class="me-2">Identity proof:</span>
                      <a (click)="download(oid)" class="link-primary cursor-pointer">Download</a>
                    </li>
                  }
                </ul>
              }
            </div>
          }
        </div>
      </div>

      <div class="card-footer bg-light border-top p-4">
        <div class="d-flex gap-2">
          <button type="button" class="btn btn-success" [disabled]="submitting()" (click)="submit(true)">Approve</button>
          <button type="button" class="btn btn-danger" [disabled]="submitting()" (click)="submit(false)">Reject</button>
        </div>
        @if (submitError()) {
          <div class="alert alert-danger mt-2 mb-0">{{ submitError() }}</div>
        }
      </div>
    </div>
  `,
  styles: [`
    .auction-task .nav-link { cursor: pointer; }
    .auction-task .nav-link.active { font-weight: 600; }
    .cursor-pointer { cursor: pointer; }
  `],
})
export class AuctionTaskViewComponent {
  data = input.required<AuctionTaskData>();
  task = input.required<Task>();

  private bank = inject(BankService);

  activeTab = signal<string>('application');
  submitting = signal(false);
  submitError = signal<string | null>(null);

  download(oid: string): void {
    const num = Number(oid);
    if (!Number.isFinite(num)) return;
    this.bank.getFileBlob(num).subscribe({
      next: (blob) => this.bank.triggerBlobDownload(blob, `document-${oid}`),
      error: () => this.submitError.set('Download failed'),
    });
  }

  submit(approve: boolean): void {
    const d = this.data();
    const aa = d?.auction_application;
    const appId = aa?.auctionApplicationId;
    if (appId == null) {
      this.submitError.set('Application ID missing');
      return;
    }
    this.submitError.set(null);
    this.submitting.set(true);
    this.bank.auctionApplicationResponse(appId, approve).subscribe({
      next: () => {
        this.submitting.set(false);
        window.history.back();
      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(err?.message ?? 'Submit failed');
      },
    });
  }
}
