import {
  Component,
  input,
  signal,
  computed,
  inject,
  effect,
} from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import { AuthService } from '../../services/auth.service';
import { LoanTaskData, Task, LoanApplicationDecisionRequest } from '../../models/bank.model';

/** Format backend checklist key to readable label (e.g. kyc_verified -> KYC verified). */
function formatChecklistLabel(key: string): string {
  return key
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase())
    .join(' ');
}

@Component({
  selector: 'app-loan-task-view',
  standalone: true,
  imports: [DatePipe, DecimalPipe],
  template: `
    <div class="loan-task layout">
      <!-- Left: Details card with tabs -->
      <div class="loan-task-details card-theme">
        <ul class="loan-task-tabs">
          @for (tab of tabs; track tab.id) {
            <li>
              <button
                type="button"
                class="loan-task-tab"
                [class.active]="activeTab() === tab.id"
                (click)="activeTab.set(tab.id)"
              >
                {{ tab.label }}
              </button>
            </li>
          }
        </ul>
        <div class="loan-task-tab-content">
          @if (activeTab() === 'customer') {
            <div class="loan-task-pane">
              @if (data().customer_profile; as cp) {
                <dl class="loan-task-dl">
                  <dt>Name</dt>
                  <dd>{{ cp.user?.['firstName'] }} {{ cp.user?.['middleName'] }} {{ cp.user?.['lastName'] }}</dd>
                  <dt>Email</dt>
                  <dd>{{ cp.user?.['email'] }}</dd>
                  <dt>Phone</dt>
                  <dd>{{ cp.user?.['phone'] }}</dd>
                  <dt>Date of birth</dt>
                  <dd>{{ cp.dateOfBirth | date:'mediumDate' }}</dd>
                  <dt>PAN</dt>
                  <dd>{{ cp.pan || '—' }}</dd>
                  <dt>Aadhaar</dt>
                  <dd>{{ cp.aadhar || '—' }}</dd>
                  @if (cp.address) {
                    <dt>Address</dt>
                    <dd>
                      {{ cp.address.addressLine1 }} {{ cp.address.addressLine2 }}<br />
                      {{ cp.address.city }}, {{ cp.address.state }} {{ cp.address.pincode }}
                    </dd>
                  }
                </dl>
              } @else {
                <p class="loan-task-muted">No customer profile.</p>
              }
            </div>
          }
          @if (activeTab() === 'loan') {
            <div class="loan-task-pane">
              @if (data().detail; as d) {
                <dl class="loan-task-dl">
                  <dt>Loan type</dt>
                  <dd>{{ d.loanType }}</dd>
                  <dt>Amount</dt>
                  <dd>{{ d.loanAmount | number:'1.2-2' }}</dd>
                  <dt>Tenure (months)</dt>
                  <dd>{{ d.loanTenure }}</dd>
                </dl>
              }
              @if (data().loan_application; as la) {
                <dl class="loan-task-dl">
                  <dt>Status</dt>
                  <dd>{{ la.status }}</dd>
                  <dt>Created</dt>
                  <dd>{{ la.createdAt | date:'medium' }}</dd>
                </dl>
              }
            </div>
          }
          @if (activeTab() === 'income') {
            <div class="loan-task-pane">
              @if (data().income; as inc) {
                <dl class="loan-task-dl">
                  <dt>Employment</dt>
                  <dd>{{ inc.salariedOrSelfEmployed }}</dd>
                  <dt>Company</dt>
                  <dd>{{ inc.companyName }}</dd>
                  <dt>Designation</dt>
                  <dd>{{ inc.designation }}</dd>
                  <dt>Gross annual income</dt>
                  <dd>{{ inc.grossAnnualIncome | number:'1.2-2' }}</dd>
                  <dt>Account / IFSC</dt>
                  <dd>{{ inc.accountNo }} / {{ inc.ifsc }}</dd>
                </dl>
              } @else {
                <p class="loan-task-muted">No income details.</p>
              }
            </div>
          }
          @if (activeTab() === 'collateral') {
            <div class="loan-task-pane">
              @if (data().collateral; as col) {
                <dl class="loan-task-dl">
                  <dt>Type</dt>
                  <dd>{{ col.collateralType }}</dd>
                  <dt>Valuation</dt>
                  <dd>{{ col.valuation | number:'1.2-2' }}</dd>
                </dl>
              } @else {
                <p class="loan-task-muted">No collateral.</p>
              }
            </div>
          }
          @if (activeTab() === 'documents') {
            <div class="loan-task-pane">
              <p class="loan-task-muted small">Document references. Use Download when available.</p>
              <ul class="loan-task-doc-list">
                @if (data().detail && data().detail.addressProof; as oid) {
                  <li><span>Address proof:</span> <button type="button" class="loan-task-link" (click)="download(oid)">Download</button></li>
                }
                @if (data().detail && data().detail.idProof; as oid) {
                  <li><span>ID proof:</span> <button type="button" class="loan-task-link" (click)="download(oid)">Download</button></li>
                }
                @if (data().income?.bankStatement; as oid) {
                  <li><span>Bank statement:</span> <button type="button" class="loan-task-link" (click)="download(oid)">Download</button></li>
                }
                @if (data().income?.paySlip; as oid) {
                  <li><span>Pay slip:</span> <button type="button" class="loan-task-link" (click)="download(oid)">Download</button></li>
                }
                @if (data().income?.itrProof; as oid) {
                  <li><span>ITR proof:</span> <button type="button" class="loan-task-link" (click)="download(oid)">Download</button></li>
                }
              </ul>
            </div>
          }
        </div>
      </div>

      <!-- Right: Checklist + decision card -->
      <div class="loan-task-actions card-theme">
        <h6 class="loan-task-heading">Loan checklist</h6>
        <div class="loan-task-checklist">
          @for (item of checklistEntries(); track item.key) {
            <label class="loan-task-check">
              <input
                type="checkbox"
                [checked]="item.checked"
                [disabled]="isManagement()"
                (change)="toggleChecklist(item.key, $any($event.target).checked)"
              />
              <span>{{ item.label }}</span>
            </label>
          }
          @if (checklistEntries().length === 0) {
            <p class="loan-task-muted small">No checklist from backend yet. Submit after ticking items.</p>
          }
        </div>
        @if (isManagement()) {
          <div class="loan-task-cibil">
            <label class="loan-task-label">CIBIL score</label>
            <input
              type="number"
              class="loan-task-input"
              min="300"
              max="900"
              [value]="cibilScore()"
              (input)="cibilScore.set($any($event.target).value ? +$any($event.target).value : null)"
              placeholder="Optional"
            />
          </div>
        }
        <div class="loan-task-buttons">
          <button type="button" class="loan-task-btn loan-task-btn-assign" [disabled]="submitting() || assigningFieldOfficer()" (click)="assignFieldOfficer()">
            {{ assigningFieldOfficer() ? 'Assigning…' : 'Assign field officer' }}
          </button>
          <button type="button" class="loan-task-btn loan-task-btn-approve" [disabled]="submitting()" (click)="rejectMode.set(false); submit(true)">
            Approve
          </button>
          <button type="button" class="loan-task-btn loan-task-btn-reject" [disabled]="submitting()" (click)="rejectMode.set(true)">
            Reject
          </button>
        </div>
        @if (assignFieldError()) {
          <div class="loan-task-error">{{ assignFieldError() }}</div>
        }
        @if (rejectMode()) {
          <div class="loan-task-reject-block">
            <label class="loan-task-label">Reject reason (required)</label>
            <textarea
              class="loan-task-input"
              rows="3"
              [value]="rejectReason()"
              (input)="rejectReason.set($any($event.target).value)"
              placeholder="Reason for rejection"
            ></textarea>
            <button type="button" class="loan-task-btn loan-task-btn-reject-confirm" [disabled]="submitting() || !rejectReason().trim()" (click)="submit(false)">
              Confirm reject
            </button>
          </div>
        }
        @if (submitError()) {
          <div class="loan-task-error">{{ submitError() }}</div>
        }
      </div>
    </div>
  `,
  styles: [`
    .loan-task.layout {
      display: grid;
      grid-template-columns: 1fr minmax(320px, 380px);
      gap: var(--space-6);
      align-items: start;
    }
    @media (max-width: 900px) {
      .loan-task.layout { grid-template-columns: 1fr; }
    }
    .card-theme {
      background: var(--glass-bg);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-lg);
      overflow: hidden;
      backdrop-filter: blur(var(--glass-blur));
    }
    .loan-task-details { }
    .loan-task-tabs {
      display: flex;
      flex-wrap: wrap;
      list-style: none;
      margin: 0;
      padding: 0;
      border-bottom: 1px solid var(--color-border);
      background: var(--color-bg-elevated);
    }
    .loan-task-tab {
      padding: var(--space-3) var(--space-4);
      font-size: var(--font-size-sm);
      font-weight: var(--font-weight-medium);
      color: var(--color-text-muted);
      background: none;
      border: none;
      border-bottom: 2px solid transparent;
      cursor: pointer;
      transition: color var(--duration-fast) var(--ease-out), border-color var(--duration-fast) var(--ease-out);
    }
    .loan-task-tab:hover { color: var(--color-text); }
    .loan-task-tab.active {
      color: var(--color-primary-600);
      border-bottom-color: var(--color-primary-500);
    }
    [data-theme='dark'] .loan-task-tab.active {
      color: var(--color-primary-400);
      border-bottom-color: var(--color-primary-400);
    }
    .loan-task-tab-content {
      padding: var(--space-6);
      color: var(--color-text);
    }
    .loan-task-dl {
      display: grid;
      grid-template-columns: auto 1fr;
      gap: var(--space-2) var(--space-4);
      margin: 0;
      font-size: var(--font-size-sm);
    }
    .loan-task-dl dt {
      color: var(--color-text-muted);
      font-weight: var(--font-weight-medium);
    }
    .loan-task-dl dd { margin: 0; }
    .loan-task-muted { color: var(--color-text-muted); margin: 0; font-size: var(--font-size-sm); }
    .loan-task-doc-list { list-style: none; margin: 0; padding: 0; }
    .loan-task-doc-list li { margin-bottom: var(--space-2); font-size: var(--font-size-sm); }
    .loan-task-link {
      background: none;
      border: none;
      color: var(--color-primary-500);
      cursor: pointer;
      font-size: inherit;
      padding: 0;
      text-decoration: underline;
    }
    .loan-task-link:hover { color: var(--color-primary-600); }
    [data-theme='dark'] .loan-task-link { color: var(--color-primary-400); }
    [data-theme='dark'] .loan-task-link:hover { color: var(--color-primary-300); }
    .loan-task-actions {
      padding: var(--space-6);
      position: sticky;
      top: var(--space-4);
    }
    .loan-task-heading {
      margin: 0 0 var(--space-4);
      font-size: var(--font-size-md);
      font-weight: var(--font-weight-semibold);
      color: var(--color-text);
    }
    .loan-task-checklist { margin-bottom: var(--space-4); }
    .loan-task-check {
      display: flex;
      align-items: center;
      gap: var(--space-2);
      margin-bottom: var(--space-2);
      font-size: var(--font-size-sm);
      color: var(--color-text);
      cursor: pointer;
    }
    .loan-task-check input[type="checkbox"] { cursor: pointer; }
    .loan-task-check:has(input:disabled) { cursor: default; opacity: 0.9; }
    .loan-task-cibil { margin-bottom: var(--space-4); }
    .loan-task-label {
      display: block;
      font-size: var(--font-size-sm);
      font-weight: var(--font-weight-medium);
      color: var(--color-text-muted);
      margin-bottom: var(--space-1);
    }
    .loan-task-input {
      width: 100%;
      max-width: 140px;
      padding: var(--space-2) var(--space-3);
      font-size: var(--font-size-sm);
      color: var(--color-text);
      background: var(--input-bg, var(--color-bg-elevated));
      border: 1px solid var(--color-border);
      border-radius: var(--radius-md);
    }
    .loan-task-reject-block .loan-task-input { max-width: none; }
    .loan-task-buttons { display: flex; flex-wrap: wrap; gap: var(--space-2); margin-bottom: var(--space-4); }
    .loan-task-btn {
      padding: var(--space-2) var(--space-4);
      font-size: var(--font-size-sm);
      font-weight: var(--font-weight-medium);
      border-radius: var(--radius-md);
      border: 1px solid transparent;
      cursor: pointer;
      transition: background-color var(--duration-fast) var(--ease-out), border-color var(--duration-fast) var(--ease-out);
    }
    .loan-task-btn:disabled { opacity: 0.6; cursor: not-allowed; }
    .loan-task-btn-approve {
      background: var(--color-primary-600);
      color: var(--color-text-inverse);
      border-color: var(--color-primary-600);
    }
    .loan-task-btn-approve:hover:not(:disabled) {
      background: var(--color-primary-700);
      border-color: var(--color-primary-700);
    }
    .loan-task-btn-reject {
      background: transparent;
      color: var(--color-danger);
      border-color: var(--color-danger);
    }
    .loan-task-btn-reject:hover:not(:disabled) { background: var(--color-danger); color: var(--color-text-inverse); }
    .loan-task-reject-block { margin-top: var(--space-4); padding-top: var(--space-4); border-top: 1px solid var(--color-border); }
    .loan-task-btn-reject-confirm {
      margin-top: var(--space-2);
      background: var(--color-danger);
      color: var(--color-text-inverse);
      border-color: var(--color-danger);
    }
    .loan-task-btn-reject-confirm:hover:not(:disabled) { filter: brightness(1.1); }
    .loan-task-btn-assign {
      background: var(--color-bg-elevated);
      color: var(--color-text);
      border-color: var(--color-border);
    }
    .loan-task-btn-assign:hover:not(:disabled) {
      background: var(--color-bg);
      border-color: var(--color-text-muted);
    }
    .loan-task-error {
      margin-top: var(--space-3);
      padding: var(--space-2) var(--space-3);
      font-size: var(--font-size-sm);
      color: var(--color-danger);
      background: var(--color-bg-elevated);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-md);
    }
  `],
})
export class LoanTaskViewComponent {
  data = input.required<LoanTaskData>();
  task = input.required<Task>();

  private bank = inject(BankService);
  private auth = inject(AuthService);

  activeTab = signal<string>('customer');
  checklist = signal<Record<string, boolean>>({});
  cibilScore = signal<number | null>(null);
  rejectReason = signal<string>('');
  rejectMode = signal(false);
  submitting = signal(false);
  submitError = signal<string | null>(null);
  assigningFieldOfficer = signal(false);
  assignFieldError = signal<string | null>(null);

  readonly tabs = [
    { id: 'customer', label: 'Customer' },
    { id: 'loan', label: 'Loan application' },
    { id: 'income', label: 'Income' },
    { id: 'collateral', label: 'Collateral' },
    { id: 'documents', label: 'Documents' },
  ];

  isManagement = () => this.auth.currentRole() === 'management';

  /** Checklist entries from backend (detail.loanOfficerCheckList) merged with local edits. */
  checklistEntries = computed(() => {
    const d = this.data();
    const raw = d?.detail?.loanOfficerCheckList;
    let parsed: Record<string, boolean> = {};
    if (raw && typeof raw === 'string') {
      try {
        parsed = JSON.parse(raw);
      } catch {}
    } else if (raw && typeof raw === 'object' && raw !== null) {
      parsed = { ...(raw as Record<string, boolean>) };
    }
    const merged = { ...parsed, ...this.checklist() };
    return Object.keys(merged)
      .sort()
      .map((key) => ({
        key,
        label: formatChecklistLabel(key),
        checked: !!merged[key],
      }));
  });

  constructor() {
    effect(() => {
      const data = this.data();
      const raw = data?.detail?.loanOfficerCheckList;
      if (raw && typeof raw === 'string') {
        try {
          this.checklist.set(JSON.parse(raw));
        } catch {}
      } else if (raw && typeof raw === 'object' && raw !== null) {
        this.checklist.set({ ...(raw as Record<string, boolean>) });
      }
    });
  }

  toggleChecklist(key: string, checked: boolean): void {
    this.checklist.update((m) => ({ ...m, [key]: checked }));
  }

  assignFieldOfficer(): void {
    const t = this.task();
    if (!t?.taskId) return;
    this.assignFieldError.set(null);
    this.assigningFieldOfficer.set(true);
    this.bank.assignFieldTask(t.taskId).subscribe({
      next: () => {
        this.assigningFieldOfficer.set(false);
        this.assignFieldError.set(null);
        window.alert('Field officer assigned successfully.');
      },
      error: (err) => {
        this.assigningFieldOfficer.set(false);
        this.assignFieldError.set(err?.message ?? 'Failed to assign field officer');
      },
    });
  }

  download(oid: string): void {
    const num = Number(oid);
    if (!Number.isFinite(num)) return;
    this.bank.getFileBlob(num).subscribe({
      next: (blob) => this.bank.triggerBlobDownload(blob, `document-${oid}`),
      error: () => this.submitError.set('Download failed'),
    });
  }

  submit(approve: boolean): void {
    if (!approve && !this.rejectReason().trim()) {
      this.submitError.set('Please enter a reject reason.');
      return;
    }
    const t = this.task();
    const d = this.data();
    if (!t || !d) return;
    this.submitError.set(null);
    this.submitting.set(true);
    const merged: Record<string, boolean> = {};
    for (const e of this.checklistEntries()) {
      merged[e.key] = e.checked;
    }
    const req: LoanApplicationDecisionRequest = {
      taskId: t.taskId,
      approve,
      rejectReason: approve ? undefined : this.rejectReason().trim() || undefined,
      loanChecklist: JSON.stringify(merged),
      cibilScore: this.isManagement() ? this.cibilScore() ?? undefined : undefined,
    };
    this.bank.loanApplicationResponse(req).subscribe({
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
