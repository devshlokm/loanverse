import { Component, input, signal, inject, effect } from '@angular/core';
import { BankService } from '../../services/bank.service';
import { FieldTaskResponseDto } from '../../models/bank.model';

@Component({
  selector: 'app-field-task-view',
  standalone: true,
  template: `
    <div class="field-task card border rounded-3 overflow-hidden">
      <div class="card-body p-4">
        <h6 class="mb-3">Customer</h6>
        @if (data().user; as profile) {
          @if (profile.user; as u) {
            <dl class="field-task-dl mb-0">
              <dt>Name</dt>
              <dd>{{ u['firstName'] }} {{ u['middleName'] }} {{ u['lastName'] }}</dd>
              <dt>Email</dt>
              <dd>{{ u['email'] }}</dd>
              <dt>Phone</dt>
              <dd>{{ u['phone'] || '—' }}</dd>
              @if (profile.dateOfBirth) {
                <dt>Date of birth</dt>
                <dd>{{ profile.dateOfBirth }}</dd>
              }
              @if (profile.pan) {
                <dt>PAN</dt>
                <dd>{{ profile.pan }}</dd>
              }
              @if (profile.address) {
                <dt>Address</dt>
                <dd>
                  {{ profile.address.addressLine1 }} {{ profile.address.addressLine2 }}<br />
                  {{ profile.address.city }}, {{ profile.address.state }} {{ profile.address.pincode }}
                </dd>
              }
            </dl>
          } @else {
            <p class="text-muted small mb-0">No user details.</p>
          }
        } @else {
          <p class="text-muted small mb-0">No customer profile.</p>
        }

        <hr class="my-4" />

        <h6 class="mb-3">Field checklist – upload documents</h6>
        <p class="text-muted small mb-3">Upload a file for each item. Existing values can be re-used or replaced.</p>

        <div class="field-checklist">
          @for (key of checklistKeys(); track key) {
            <div class="field-checklist-item mb-3">
              <label class="form-label small text-capitalize">{{ formatKey(key) }}</label>
              <div class="d-flex align-items-center gap-2 flex-wrap">
                @if (getExistingValue(key); as val) {
                  <span class="badge bg-secondary me-2">Uploaded</span>
                  <button type="button" class="btn btn-sm btn-outline-primary" (click)="download(val)">Download</button>
                }
                <input
                  type="file"
                  class="form-control form-control-sm"
                  style="max-width: 280px;"
                  (change)="onFile(key, $event)"
                />
                @if (getSelectedFile(key); as f) {
                  <span class="small text-muted">{{ f.name }}</span>
                }
              </div>
            </div>
          }
        </div>

        <div class="d-flex gap-2 mt-4">
          <button type="button" class="btn btn-primary" [disabled]="submitting()" (click)="submit()">
            {{ submitting() ? 'Saving…' : 'Save field task response' }}
          </button>
        </div>
        @if (submitError()) {
          <div class="alert alert-danger mt-2 mb-0">{{ submitError() }}</div>
        }
      </div>
    </div>
  `,
  styles: [`
    .field-checklist-item label { margin-bottom: 0.25rem; }
    .field-task-dl { display: grid; grid-template-columns: auto 1fr; gap: 0.25rem 1rem; align-items: baseline; }
    .field-task-dl dt { color: var(--color-text-muted); font-weight: 500; margin: 0; }
    .field-task-dl dd { margin: 0; }
  `],
})
export class FieldTaskViewComponent {
  data = input.required<FieldTaskResponseDto>();
  taskId = input.required<number>();

  private bank = inject(BankService);

  /** Default checklist keys when server sends none or empty object */
  private static readonly DEFAULT_CHECKLIST_KEYS = [
    'address_proof',
    'id_proof',
    'bank_statement',
    'pay_slip',
    'itr_proof',
    'property_documents',
    'property_valuation_report',
    'noc_document',
    'ownership_document',
    'documents',
    'ownership_documents',
  ] as const;

  /** Keys from server checklist (and any we add). Never empty – falls back to DEFAULT_CHECKLIST_KEYS. */
  checklistKeys = signal<string[]>([...FieldTaskViewComponent.DEFAULT_CHECKLIST_KEYS]);
  /** Key -> File for new uploads */
  filesToUpload = signal<Record<string, File>>({});
  submitting = signal(false);
  submitError = signal<string | null>(null);

  constructor() {
    effect(() => {
      const d = this.data();
      const checklist =
        d?.fieldOfficerChecklist &&
        typeof d.fieldOfficerChecklist === 'object' &&
        !Array.isArray(d.fieldOfficerChecklist)
          ? d.fieldOfficerChecklist
          : null;
      const keys =
        checklist && Object.keys(checklist).length > 0
          ? Object.keys(checklist)
          : [...FieldTaskViewComponent.DEFAULT_CHECKLIST_KEYS];
      this.checklistKeys.set(keys);
    });
  }

  formatKey(key: string): string {
    return key.replace(/_/g, ' ');
  }

  getExistingValue(key: string): string | null {
    const val = this.data()?.fieldOfficerChecklist?.[key];
    return val && String(val).trim() ? val : null;
  }

  getSelectedFile(key: string): File | null {
    return this.filesToUpload()[key] ?? null;
  }

  onFile(key: string, event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input?.files?.[0];
    if (file) {
      this.filesToUpload.update((m) => ({ ...m, [key]: file }));
    }
  }

  download(oid: string): void {
    const num = Number(oid);
    if (!Number.isFinite(num)) return;
    this.bank.getFileBlob(num).subscribe({
      next: (blob) => this.bank.triggerBlobDownload(blob, `document-${oid}`),
      error: () => this.submitError.set('Download failed'),
    });
  }

  submit(): void {
    const d = this.data();
    const taskId = this.taskId();
    if (!d || !taskId) return;

    this.submitError.set(null);
    this.submitting.set(true);

    const existing = d.fieldOfficerChecklist ?? {};
    const fieldCheckList: Record<string, string> = {};
    for (const key of this.checklistKeys()) {
      if (this.filesToUpload()[key]) {
        fieldCheckList[key] = ''; // backend will inject OID from file part
      } else if (existing[key]) {
        fieldCheckList[key] = existing[key];
      }
    }

    const responseJson = JSON.stringify({
      taskId,
      field_check_list: fieldCheckList,
    });

    const uploads = this.filesToUpload();
    const validFiles = Object.entries(uploads).filter(
      (entry): entry is [string, File] => entry[1] instanceof File && entry[1].size >= 0
    );
    const hasFiles = validFiles.length > 0;
    if (hasFiles) {
      const formData = new FormData();
      formData.append('taskId', String(taskId));
      formData.append('responseJson', responseJson);
      for (const [key, file] of validFiles) {
        formData.append(key, file);
      }
      this.bank.fieldTaskResponseMultipart(formData).subscribe({
        next: () => {
          this.submitting.set(false);
          this.filesToUpload.set({});
          window.history.back();
        },
        error: (err) => {
          this.submitting.set(false);
          this.submitError.set(err?.message ?? 'Submit failed');
        },
      });
    } else {
      this.bank.fieldTaskResponse({ taskId, responseJson }).subscribe({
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
}
