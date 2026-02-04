import {
  Component,
  inject,
  OnInit,
  signal,
  computed,
} from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { CustomerService } from '../../services/customer.service';
import {
  GetValidationsResponse,
  LoanValidationsDto,
  UserProfileDto,
} from '../../models/customer.model';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import { LucideAngularModule } from 'lucide-angular';

const LOAN_TYPES: string[] = [
  'personal_loan_no_collateral',
  'home_loan',
  'auto_loan',
  'personal_loan_property',
  'personal_loan_jewellery',
  'personal_loan_securities',
];

const COLLATERAL_LOAN_TYPES = new Set<string>([
  'home_loan',
  'auto_loan',
  'personal_loan_property',
  'personal_loan_auto',
  'personal_loan_jewellery',
  'personal_loan_securities',
]);

@Component({
  selector: 'app-new-loan-application',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    PageHeaderComponent,
    LucideAngularModule,
    DecimalPipe,
  ],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header
        [title]="pageTitle()"
        backLink="/cust/dashboard"
      />

      @if (loadingContinue()) {
        <div class="alert alert-info d-flex align-items-center gap-2">
          <span class="spinner-border spinner-border-sm" role="status"></span>
          Loading your application…
        </div>
      } @else if (continueError()) {
        <div class="alert alert-warning">
          {{ continueError() }}
          <a routerLink="/cust/dashboard">Go to dashboard</a>
        </div>
      } @else if (!loanType()) {
        <div class="alert alert-warning">
          No loan type selected. <a routerLink="/cust/dashboard">Go to dashboard</a> and choose a loan type.
        </div>
      } @else if (validationsError()) {
        <div class="alert alert-danger">
          Could not load validations. Please try again.
        </div>
      } @else if (validations()) {
        <div class="glass-card mb-4">
          <div class="d-flex gap-2 flex-wrap mb-3">
            @for (s of steps(); track s.id) {
              <button
                type="button"
                class="btn btn-sm"
                [class.btn-primary]="step() === s.id"
                [class.btn-outline-secondary]="step() !== s.id"
                [disabled]="step() < s.id"
                (click)="goToStep(s.id)"
              >
                {{ s.label }}
              </button>
            }
          </div>

          @if (step() === 1) {
            <form [formGroup]="loanForm" (ngSubmit)="nextFromLoan()">
              <h3 class="h5 mb-3">Loan details</h3>
              <div class="row g-3">
                <div class="col-md-6">
                  <label class="form-label">Loan amount <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="loanAmount" placeholder="Amount"
                    [class.is-invalid]="loanForm.get('loanAmount')?.invalid && loanForm.get('loanAmount')?.touched" />
                  @if (validations()!.validations.min_loan_amount != null || validations()!.validations.max_loan_amount != null) {
                    <small class="text-muted d-block">
                      {{ (validations()!.validations.min_loan_amount ?? 0) | number }} – {{ validations()!.validations.max_loan_amount != null ? (validations()!.validations.max_loan_amount | number) : '∞' }}
                    </small>
                  }
                  @if (loanForm.get('loanAmount')?.invalid && loanForm.get('loanAmount')?.touched) {
                    <div class="invalid-feedback d-block">{{ errorMsg(loanForm, 'loanAmount') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">Tenure (months) <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="loanTenure" placeholder="Months"
                    [class.is-invalid]="loanForm.get('loanTenure')?.invalid && loanForm.get('loanTenure')?.touched" />
                  @if (validations()!.validations.min_tenure_months != null || validations()!.validations.max_tenure_months != null) {
                    <small class="text-muted d-block">
                      {{ validations()!.validations.min_tenure_months ?? 0 }} – {{ validations()!.validations.max_tenure_months ?? '∞' }} months
                    </small>
                  }
                  @if (loanForm.get('loanTenure')?.invalid && loanForm.get('loanTenure')?.touched) {
                    <div class="invalid-feedback d-block">{{ errorMsg(loanForm, 'loanTenure') }}</div>
                  }
                </div>
                <div class="col-12">
                  <div class="form-check">
                    <input type="checkbox" class="form-check-input" formControlName="termsAndCondition" id="tac"
                      [class.is-invalid]="loanForm.get('termsAndCondition')?.invalid && loanForm.get('termsAndCondition')?.touched" />
                    <label class="form-check-label" for="tac">I accept the terms and conditions <span class="text-danger">*</span></label>
                  </div>
                  @if (loanForm.get('termsAndCondition')?.invalid && loanForm.get('termsAndCondition')?.touched) {
                    <div class="invalid-feedback d-block">{{ errorMsg(loanForm, 'termsAndCondition') }}</div>
                  }
                </div>
              </div>
              <div class="mt-4">
                <button type="submit" class="btn btn-primary">Next</button>
              </div>
            </form>
          }

          @if (step() === 2 && collateralRequired()) {
            <form [formGroup]="collateralFormForType()" (ngSubmit)="nextFromCollateral()">
              <h3 class="h5 mb-3">Collateral details</h3>
              @switch (loanType()) {
                @case ('auto_loan') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;) <span class="text-danger">*</span></label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01"
                        [class.is-invalid]="collateralFormForType().get('valuation')?.invalid && collateralFormForType().get('valuation')?.touched" />
                      @if (collateralFormForType().get('valuation')?.invalid && collateralFormForType().get('valuation')?.touched) {
                        <div class="invalid-feedback d-block">{{ errorMsg(collateralFormForType(), 'valuation') }}</div>
                      }
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Vehicle type <span class="text-danger">*</span></label>
                      <select class="form-select" formControlName="type">
                        <option value="WHEELER_4">4 Wheeler</option>
                        <option value="WHEELER_2">2 Wheeler</option>
                      </select>
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Make <span class="text-danger">*</span></label>
                      <input type="text" class="form-control" formControlName="make"
                        [class.is-invalid]="collateralFormForType().get('make')?.invalid && collateralFormForType().get('make')?.touched" />
                      @if (collateralFormForType().get('make')?.invalid && collateralFormForType().get('make')?.touched) {
                        <div class="invalid-feedback d-block">{{ errorMsg(collateralFormForType(), 'make') }}</div>
                      }
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Model <span class="text-danger">*</span></label>
                      <input type="text" class="form-control" formControlName="model"
                        [class.is-invalid]="collateralFormForType().get('model')?.invalid && collateralFormForType().get('model')?.touched" />
                      @if (collateralFormForType().get('model')?.invalid && collateralFormForType().get('model')?.touched) {
                        <div class="invalid-feedback d-block">{{ errorMsg(collateralFormForType(), 'model') }}</div>
                      }
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Purchase year <span class="text-danger">*</span></label>
                      <input type="number" class="form-control" formControlName="purchase_year"
                        [class.is-invalid]="collateralFormForType().get('purchase_year')?.invalid && collateralFormForType().get('purchase_year')?.touched" />
                      @if (collateralFormForType().get('purchase_year')?.invalid && collateralFormForType().get('purchase_year')?.touched) {
                        <div class="invalid-feedback d-block">{{ errorMsg(collateralFormForType(), 'purchase_year') }}</div>
                      }
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Ownership document <span class="text-danger">*</span></label>
                      <input type="file" class="form-control" (change)="onFile($event, 'ownership_document')" accept=".pdf,.jpg,.jpeg,.png" />
                      <small class="text-muted d-block">Required for submission</small>
                    </div>
                  </div>
                }
                @case ('personal_loan_auto') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;)</label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Vehicle type</label>
                      <select class="form-select" formControlName="type">
                        <option value="WHEELER_4">4 Wheeler</option>
                        <option value="WHEELER_2">2 Wheeler</option>
                      </select>
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Make</label>
                      <input type="text" class="form-control" formControlName="make" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Model</label>
                      <input type="text" class="form-control" formControlName="model" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Purchase year</label>
                      <input type="number" class="form-control" formControlName="purchase_year" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Ownership document</label>
                      <input type="file" class="form-control" (change)="onFile($event, 'ownership_document')" accept=".pdf,.jpg,.jpeg,.png" />
                    </div>
                  </div>
                }
                @case ('home_loan') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;)</label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01" />
                    </div>
                    <div class="col-12">
                      <label class="form-label">Address line 1</label>
                      <input type="text" class="form-control" formControlName="addressLine1" />
                    </div>
                    <div class="col-12">
                      <label class="form-label">Address line 2</label>
                      <input type="text" class="form-control" formControlName="addressLine2" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">Pincode</label>
                      <input type="text" class="form-control" formControlName="pincode" maxlength="6" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">City</label>
                      <input type="text" class="form-control" formControlName="city" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">State</label>
                      <input type="text" class="form-control" formControlName="state" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Area (sq m)</label>
                      <input type="number" class="form-control" formControlName="area" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <div class="form-check mt-4">
                        <input type="checkbox" class="form-check-input" formControlName="legal_clearance" id="legal_clearance" />
                        <label class="form-check-label" for="legal_clearance">Legal clearance</label>
                      </div>
                    </div>
                    <div class="col-12">
                      <label class="form-label">Property documents</label>
                      <input type="file" class="form-control" (change)="onFile($event, 'property_documents')" accept=".pdf,.jpg,.jpeg,.png" />
                    </div>
                  </div>
                }
                @case ('personal_loan_property') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;)</label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01" />
                    </div>
                    <div class="col-12">
                      <label class="form-label">Address line 1</label>
                      <input type="text" class="form-control" formControlName="addressLine1" />
                    </div>
                    <div class="col-12">
                      <label class="form-label">Address line 2</label>
                      <input type="text" class="form-control" formControlName="addressLine2" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">Pincode</label>
                      <input type="text" class="form-control" formControlName="pincode" maxlength="6" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">City</label>
                      <input type="text" class="form-control" formControlName="city" />
                    </div>
                    <div class="col-md-4">
                      <label class="form-label">State</label>
                      <input type="text" class="form-control" formControlName="state" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Area (sq m)</label>
                      <input type="number" class="form-control" formControlName="area" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <div class="form-check mt-4">
                        <input type="checkbox" class="form-check-input" formControlName="legal_clearance" id="legal_clearance" />
                        <label class="form-check-label" for="legal_clearance">Legal clearance</label>
                      </div>
                    </div>
                    <div class="col-12">
                      <label class="form-label">Property documents</label>
                      <input type="file" class="form-control" (change)="onFile($event, 'property_documents')" accept=".pdf,.jpg,.jpeg,.png" />
                    </div>
                  </div>
                }
                @case ('personal_loan_jewellery') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;)</label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Type</label>
                      <select class="form-select" formControlName="type">
                        <option value="gold">Gold</option>
                        <option value="silver">Silver</option>
                      </select>
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Weight</label>
                      <input type="number" class="form-control" formControlName="weight" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Purity</label>
                      <input type="number" class="form-control" formControlName="purity" step="0.01" />
                    </div>
                    <div class="col-12">
                      <label class="form-label">Documents</label>
                      <input type="file" class="form-control" (change)="onFile($event, 'documents')" accept=".pdf,.jpg,.jpeg,.png" />
                    </div>
                  </div>
                }
                @case ('personal_loan_securities') {
                  <div class="row g-3">
                    <div class="col-md-6">
                      <label class="form-label">Valuation (&#8377;)</label>
                      <input type="number" class="form-control" formControlName="valuation" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Type</label>
                      <select class="form-select" formControlName="type">
                        <option value="share">Share</option>
                        <option value="bond">Bond</option>
                        <option value="MF">MF</option>
                      </select>
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">ISIN (12 chars)</label>
                      <input type="text" class="form-control" formControlName="isin" maxlength="12" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Quantity</label>
                      <input type="number" class="form-control" formControlName="quantity" step="0.01" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Demat account number</label>
                      <input type="text" class="form-control" formControlName="demat_account_number" />
                    </div>
                    <div class="col-md-6">
                      <label class="form-label">Ownership documents</label>
                      <input type="file" class="form-control" (change)="onFile($event, 'ownership_documents')" accept=".pdf,.jpg,.jpeg,.png" />
                    </div>
                  </div>
                }
                @default {}
              }
              <div class="mt-4">
                <button type="button" class="btn btn-outline-secondary me-2" (click)="goToStep(1)">Back</button>
                <button type="submit" class="btn btn-primary">Next</button>
              </div>
            </form>
          }

          @if ((step() === 2 && !collateralRequired()) || (step() === 3 && collateralRequired())) {
            <form [formGroup]="incomeForm" (ngSubmit)="nextFromIncome()">
              <h3 class="h5 mb-3">Income details</h3>
              @if (incomeForm.invalid && (incomeForm.touched || incomeSubmitAttempted())) {
                <div class="alert alert-warning py-2 mb-3">
                  Please fix the errors below before continuing.
                </div>
              }
              <div class="row g-3">
                <div class="col-12">
                  <label class="form-label">Employment type <span class="text-danger">*</span></label>
                  <select class="form-select" formControlName="employmentType"
                    [class.is-invalid]="incomeForm.get('employmentType')?.invalid && (incomeForm.get('employmentType')?.touched || incomeSubmitAttempted())">
                    <option value="salaried">Salaried</option>
                    <option value="self_employed">Self employed</option>
                  </select>
                  @if (incomeForm.get('employmentType')?.invalid && (incomeForm.get('employmentType')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'employmentType') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">Company name <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="companyName"
                    [class.is-invalid]="incomeForm.get('companyName')?.invalid && (incomeForm.get('companyName')?.touched || incomeSubmitAttempted())" />
                  @if (incomeForm.get('companyName')?.invalid && (incomeForm.get('companyName')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'companyName') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">Designation <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="designation"
                    [class.is-invalid]="incomeForm.get('designation')?.invalid && (incomeForm.get('designation')?.touched || incomeSubmitAttempted())" />
                  @if (incomeForm.get('designation')?.invalid && (incomeForm.get('designation')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'designation') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">Gross annual income (&#8377;) <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="grossAnnualIncome" step="0.01" min="0"
                    [class.is-invalid]="incomeForm.get('grossAnnualIncome')?.invalid && (incomeForm.get('grossAnnualIncome')?.touched || incomeSubmitAttempted())" />
                  @if (incomeForm.get('grossAnnualIncome')?.invalid && (incomeForm.get('grossAnnualIncome')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'grossAnnualIncome') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">Account number <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="accountNo" placeholder="9–20 digits"
                    [class.is-invalid]="incomeForm.get('accountNo')?.invalid && (incomeForm.get('accountNo')?.touched || incomeSubmitAttempted())" />
                  <small class="text-muted d-block">9 to 20 digits</small>
                  @if (incomeForm.get('accountNo')?.invalid && (incomeForm.get('accountNo')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'accountNo') }}</div>
                  }
                </div>
                <div class="col-md-6">
                  <label class="form-label">IFSC (optional)</label>
                  <input type="text" class="form-control" formControlName="ifsc" maxlength="11" placeholder="e.g. SBIN0001234"
                    [class.is-invalid]="incomeForm.get('ifsc')?.invalid && (incomeForm.get('ifsc')?.touched || incomeSubmitAttempted())" />
                  @if (incomeForm.get('ifsc')?.invalid && (incomeForm.get('ifsc')?.touched || incomeSubmitAttempted())) {
                    <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'ifsc') }}</div>
                  }
                </div>
                @if (incomeForm.get('employmentType')?.value === 'self_employed') {
                  <div class="col-md-6">
                    <label class="form-label">GST number (optional)</label>
                    <input type="text" class="form-control" formControlName="gstNumber"
                      [class.is-invalid]="incomeForm.get('gstNumber')?.invalid && (incomeForm.get('gstNumber')?.touched || incomeSubmitAttempted())" />
                    @if (incomeForm.get('gstNumber')?.invalid && (incomeForm.get('gstNumber')?.touched || incomeSubmitAttempted())) {
                      <div class="invalid-feedback d-block">{{ errorMsg(incomeForm, 'gstNumber') }}</div>
                    }
                  </div>
                }
              </div>
              <div class="mt-4">
                <button type="button" class="btn btn-outline-secondary me-2" (click)="goToStep(collateralRequired() ? 2 : 1)">Back</button>
                <button type="submit" class="btn btn-primary">Next</button>
              </div>
            </form>
          }

          @if ((step() === 3 && !collateralRequired()) || (step() === 4 && collateralRequired())) {
            <form [formGroup]="documentsForm" (ngSubmit)="nextFromDocuments()">
              <h3 class="h5 mb-3">Documents</h3>
              <div class="row g-3">
                <div class="col-md-6">
                  <label class="form-label">Address proof <span class="text-danger">*</span></label>
                  <input type="file" class="form-control" (change)="onFile($event, 'address_proof')" accept=".pdf,.jpg,.jpeg,.png" />
                  <small class="text-muted d-block">Required for submission</small>
                </div>
                <div class="col-md-6">
                  <label class="form-label">ID proof <span class="text-danger">*</span></label>
                  <input type="file" class="form-control" (change)="onFile($event, 'id_proof')" accept=".pdf,.jpg,.jpeg,.png" />
                  <small class="text-muted d-block">Required for submission</small>
                </div>
                <div class="col-md-6">
                  <label class="form-label">ITR proof (optional)</label>
                  <input type="file" class="form-control" (change)="onFile($event, 'itr_proof')" accept=".pdf,.jpg,.jpeg,.png" />
                </div>
                <div class="col-md-6">
                  <label class="form-label">Pay slip (optional)</label>
                  <input type="file" class="form-control" (change)="onFile($event, 'pay_slip')" accept=".pdf,.jpg,.jpeg,.png" />
                </div>
                <div class="col-md-6">
                  <label class="form-label">Bank statement (optional)</label>
                  <input type="file" class="form-control" (change)="onFile($event, 'bank_statement')" accept=".pdf,.jpg,.jpeg,.png" />
                </div>
              </div>
              <div class="mt-4">
                <button type="button" class="btn btn-outline-secondary me-2" (click)="goToStep(collateralRequired() ? 3 : 2)">Back</button>
                <button type="submit" class="btn btn-primary">Next</button>
              </div>
            </form>
          }

          @if ((step() === 4 && !collateralRequired()) || (step() === 5 && collateralRequired())) {
            <div>
              <h3 class="h5 mb-3">Confirm & submit</h3>
              @if (profile(); as p) {
                <div class="glass-card mb-3 p-3">
                  <h4 class="h6 mb-2">Profile</h4>
                  <p class="mb-1">{{ p.firstName }} {{ p.lastName }}, {{ p.email }}</p>
                  <p class="mb-0 small text-muted">{{ p.addressLine1 }}, {{ p.city }} {{ p.pincode }}</p>
                </div>
              }
              @if (applicationNumber()) {
                <p class="text-muted mb-2">Application #{{ applicationNumber() }} – draft saved.</p>
              }
              <p class="mb-3">Click below to submit your application for review.</p>
              <button type="button" class="btn btn-outline-secondary me-2" (click)="goToStep(collateralRequired() ? 4 : 3)">Back</button>
              <button type="button" class="btn btn-primary" [disabled]="submitting()" (click)="submit()">
                @if (submitting()) {
                  <span class="spinner-border spinner-border-sm me-1" role="status"></span>
                }
                Submit application
              </button>
            </div>
          }
        </div>

        @if (applicationNumber() && step() < (collateralRequired() ? 5 : 4)) {
          <div class="alert alert-info mb-0">
            Application #{{ applicationNumber() }} – progress saved. You can continue or return later from the dashboard.
          </div>
        }

        @if (submitSuccess()) {
          <div class="glass-card p-4 text-center">
            <h3 class="h5 text-success mb-2">Application submitted</h3>
            <p class="mb-2">Your application number is <strong>#{{ applicationNumber() }}</strong>.</p>
            <a [routerLink]="['/cust/application', applicationNumber()]" class="btn btn-primary me-2">View application</a>
            <a routerLink="/cust/dashboard" class="btn btn-outline-secondary">Back to dashboard</a>
          </div>
        }
      }
    </div>
  `,
  styles: [],
})
export class NewLoanApplicationComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private fb = inject(FormBuilder);
  private customer = inject(CustomerService);

  loanType = signal<string | null>(null);
  validations = signal<GetValidationsResponse | null>(null);
  validationsError = signal(false);
  /** True when continuing by id and we are still loading the application */
  loadingContinue = signal(false);
  /** Set when continuing by id but load failed or no loan type could be resolved */
  continueError = signal<string | null>(null);
  profile = signal<UserProfileDto | null>(null);
  step = signal(1);
  applicationNumber = signal<number | null>(null);
  submitting = signal(false);
  submitSuccess = signal(false);
  /** Set when user clicks Next on Income step so we can show validation summary even before fields are touched */
  incomeSubmitAttempted = signal(false);
  private fileMap: { [key: string]: File | File[] } = {};

  /** Whether current loan type requires a collateral step (per backend DTOs). */
  collateralRequired = computed(() => COLLATERAL_LOAN_TYPES.has(this.loanType() ?? ''));

  steps = computed(() => {
    const hasCol = this.collateralRequired();
    return hasCol
      ? [
          { id: 1, label: 'Loan' },
          { id: 2, label: 'Collateral' },
          { id: 3, label: 'Income' },
          { id: 4, label: 'Documents' },
          { id: 5, label: 'Confirm' },
        ]
      : [
          { id: 1, label: 'Loan' },
          { id: 2, label: 'Income' },
          { id: 3, label: 'Documents' },
          { id: 4, label: 'Confirm' },
        ];
  });

  pageTitle = computed(() => {
    const t = this.loanType();
    if (!t) return 'New application';
    return 'Apply for ' + t.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
  });

  loanForm: FormGroup;
  collateralAutoForm: FormGroup;
  collateralPropertyForm: FormGroup;
  collateralJewelleryForm: FormGroup;
  collateralSecuritiesForm: FormGroup;
  incomeForm: FormGroup;
  documentsForm: FormGroup;

  constructor() {
    this.loanForm = this.fb.group({
      loanAmount: [null, [Validators.required, Validators.min(1)]],
      loanTenure: [null, [Validators.required, Validators.min(1)]],
      termsAndCondition: [false, Validators.requiredTrue],
    });
    // Auto: valuation, type (WHEELER_4|WHEELER_2), make, model, purchase_year; ownership_document from file
    this.collateralAutoForm = this.fb.group({
      valuation: [null, [Validators.required, Validators.min(0.01)]],
      type: ['WHEELER_4', Validators.required],
      make: ['', Validators.required],
      model: ['', Validators.required],
      purchase_year: [null, [Validators.required, Validators.min(1900), Validators.max(2100)]],
    });
    // Property: valuation, address, area, legal_clearance; property_documents from file
    this.collateralPropertyForm = this.fb.group({
      valuation: [null, [Validators.required, Validators.min(0.01)]],
      addressLine1: ['', Validators.required],
      addressLine2: [''],
      pincode: ['', [Validators.required, Validators.pattern(/^[0-9]{6}$/)]],
      city: ['', Validators.required],
      state: ['', Validators.required],
      area: [null, [Validators.required, Validators.min(0.01)]],
      legal_clearance: [false, Validators.required],
    });
    // Jewellery: valuation, type (gold|silver), weight, purity; documents from file
    this.collateralJewelleryForm = this.fb.group({
      valuation: [null, [Validators.required, Validators.min(0.01)]],
      type: ['gold', Validators.required],
      weight: [null, [Validators.required, Validators.min(0.01)]],
      purity: [null, [Validators.required, Validators.min(0.01)]],
    });
    // Securities: valuation, type (share|bond|MF), isin, quantity, demat_account_number; ownership_documents from file
    this.collateralSecuritiesForm = this.fb.group({
      valuation: [null, [Validators.required, Validators.min(0.01)]],
      type: ['share', Validators.required],
      isin: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{12}$/)]],
      quantity: [null, [Validators.required, Validators.min(0.01)]],
      demat_account_number: ['', Validators.required],
    });
    this.incomeForm = this.fb.group({
      employmentType: ['salaried', Validators.required],
      companyName: ['', Validators.required],
      designation: ['', Validators.required],
      grossAnnualIncome: [null, [Validators.required, Validators.min(0.01)]],
      accountNo: ['', [Validators.required, Validators.pattern(/^[0-9]{9,20}$/)]],
      ifsc: ['', [Validators.pattern(/^[A-Z]{4}0[A-Z0-9]{6}$/)]],
      gstNumber: [''],
    });
    this.documentsForm = this.fb.group({});
  }

  ngOnInit(): void {
    this.route.queryParams.subscribe((params) => {
      const type = (params['type'] as string) || null;
      const idParam = params['id'];
      const appId = idParam != null ? Number(idParam) : null;

      if (appId != null && !type) {
        this.loadingContinue.set(true);
        this.continueError.set(null);
        this.customer.getLoanApplicationFull(appId).subscribe({
          next: (res) => {
            this.loadingContinue.set(false);
            const stateStr = res.loan_application?.state;
            const detail = res.detail as { loanType?: string; [key: string]: unknown } | null | undefined;
            let loanTypeFromDetail = detail?.loanType ?? null;
            if (!loanTypeFromDetail && stateStr) {
              try {
                const state = JSON.parse(stateStr) as Record<string, unknown>;
                const loan = state['loan'] as Record<string, unknown> | undefined;
                const lt = loan?.['loanType'] ?? loan?.['loan_type'];
                loanTypeFromDetail = typeof lt === 'string' ? lt : null;
              } catch {
                // ignore
              }
            }
            if (loanTypeFromDetail && LOAN_TYPES.includes(loanTypeFromDetail)) {
              this.loanType.set(loanTypeFromDetail);
              this.applicationNumber.set(appId);
              this.continueError.set(null);
              this.validationsError.set(false);
              this.validationsApplied = false;
              this.customer.getValidations(loanTypeFromDetail).subscribe({
                next: (valRes) => {
                  this.validations.set(valRes);
                  this.applyValidationsToForm(valRes.validations);
                },
                error: () => this.validationsError.set(true),
              });
            } else {
              this.continueError.set('Could not load loan type for this application. Please start a new application from the dashboard.');
            }
            if (stateStr) {
              try {
                const state = JSON.parse(stateStr) as Record<string, unknown>;
                const loan = state['loan'] as Record<string, unknown> | undefined;
                const income = state['income'] as Record<string, unknown> | undefined;
                if (loan) {
                  this.loanForm.patchValue({
                    loanAmount: loan['loanAmount'] ?? loan['loan_amount'],
                    loanTenure: loan['loanTenure'] ?? loan['loan_tenure'],
                    termsAndCondition: loan['termsAndCondition'] ?? loan['terms_and_condition'],
                  });
                  const col = loan['collateral'] as Record<string, unknown> | undefined;
                  if (col && typeof col === 'object') {
                    const lt = loanTypeFromDetail;
                    if (lt === 'auto_loan' || lt === 'personal_loan_auto') {
                      this.collateralAutoForm.patchValue({
                        valuation: col['valuation'],
                        type: col['type'] ?? 'WHEELER_4',
                        make: col['make'] ?? '',
                        model: col['model'] ?? '',
                        purchase_year: col['purchase_year'],
                      });
                    } else if (lt === 'home_loan' || lt === 'personal_loan_property') {
                      const prop = col['property'] as Record<string, unknown> | undefined;
                      const addr = prop?.['address'] as Record<string, unknown> | undefined;
                      this.collateralPropertyForm.patchValue({
                        valuation: col['valuation'],
                        addressLine1: addr?.['addressLine1'] ?? '',
                        addressLine2: addr?.['addressLine2'] ?? '',
                        pincode: addr?.['pincode'] ?? '',
                        city: addr?.['city'] ?? '',
                        state: addr?.['state'] ?? '',
                        area: prop?.['area'],
                        legal_clearance: prop?.['legal_clearance'] ?? false,
                      });
                    } else if (lt === 'personal_loan_jewellery') {
                      this.collateralJewelleryForm.patchValue({
                        valuation: col['valuation'],
                        type: col['type'] ?? 'gold',
                        weight: col['weight'],
                        purity: col['purity'],
                      });
                    } else if (lt === 'personal_loan_securities') {
                      this.collateralSecuritiesForm.patchValue({
                        valuation: col['valuation'],
                        type: col['type'] ?? 'share',
                        isin: col['isin'] ?? '',
                        quantity: col['quantity'],
                        demat_account_number: col['demat_account_number'] ?? '',
                      });
                    }
                  }
                }
                if (income) {
                  this.incomeForm.patchValue({
                    employmentType: income['employmentType'] ?? income['employment_type'],
                    companyName: income['companyName'] ?? income['company_name'],
                    designation: income['designation'],
                    grossAnnualIncome: income['grossAnnualIncome'] ?? income['gross_annual_income'],
                    accountNo: income['accountNo'] ?? income['account_no'],
                    ifsc: income['ifsc'],
                    gstNumber: income['gstNumber'] ?? income['gst_number'],
                  });
                }
              } catch {
                // ignore parse error
              }
            }
          },
          error: () => {
            this.loadingContinue.set(false);
            this.continueError.set('Could not load your application. Please try again or start a new application.');
          },
        });
        this.customer.getUser().subscribe({ next: (p) => this.profile.set(p), error: () => {} });
        return;
      }

      if (!type || !LOAN_TYPES.includes(type)) {
        this.loanType.set(null);
        return;
      }
      this.loanType.set(type);
      if (appId != null) this.applicationNumber.set(appId);
      this.validationsError.set(false);
      this.validationsApplied = false;
      this.customer.getValidations(type).subscribe({
        next: (res) => {
          this.validations.set(res);
          this.applyValidationsToForm(res.validations);
        },
        error: () => this.validationsError.set(true),
      });
      this.customer.getUser().subscribe({
        next: (p) => this.profile.set(p),
        error: () => {},
      });
    });
  }

  goToStep(s: number): void {
    this.step.set(s);
  }

  /** Returns validation error message for a control (for display under invalid fields). */
  errorMsg(form: FormGroup, controlName: string): string {
    const c = form.get(controlName);
    if (!c?.errors) return '';
    const e = c.errors;
    if (e['required']) return 'Required';
    if (e['requiredTrue']) return 'You must accept the terms and conditions';
    if (e['min']) return `Minimum is ${e['min'].min}`;
    if (e['max']) return `Maximum is ${e['max'].max}`;
    if (e['minlength']) return `At least ${e['minlength'].requiredLength} characters`;
    if (e['maxlength']) return `At most ${e['maxlength'].requiredLength} characters`;
    if (e['pattern']) return 'Invalid format';
    return 'Invalid value';
  }

  /** Returns the collateral form for the current loan type (for step 2 when collateral required). */
  collateralFormForType(): FormGroup {
    const t = this.loanType();
    if (t === 'auto_loan' || t === 'personal_loan_auto') return this.collateralAutoForm;
    if (t === 'home_loan' || t === 'personal_loan_property') return this.collateralPropertyForm;
    if (t === 'personal_loan_jewellery') return this.collateralJewelleryForm;
    if (t === 'personal_loan_securities') return this.collateralSecuritiesForm;
    return this.collateralAutoForm; // fallback
  }

  nextFromCollateral(): void {
    const form = this.collateralFormForType();
    form.markAllAsTouched();
    if (form.invalid) return;
    this.saveState();
    this.step.set(3);
  }

  private buildState(): object {
    const type = this.loanType();
    const loan: Record<string, unknown> = {
      loanType: type,
      loanAmount: this.loanForm.value.loanAmount,
      loanTenure: this.loanForm.value.loanTenure,
      termsAndCondition: this.loanForm.value.termsAndCondition,
    };
    if (type && COLLATERAL_LOAN_TYPES.has(type)) {
      const col = this.buildCollateralForType(type);
      if (col) loan['collateral'] = col;
    }
    const income: Record<string, unknown> = {
      employmentType: this.incomeForm.value.employmentType,
      companyName: this.incomeForm.value.companyName,
      designation: this.incomeForm.value.designation,
      grossAnnualIncome: this.incomeForm.value.grossAnnualIncome,
      accountNo: this.incomeForm.value.accountNo,
      ifsc: this.incomeForm.value.ifsc || undefined,
      gstNumber: this.incomeForm.value.gstNumber || undefined,
    };
    const state: Record<string, unknown> = {
      loanApplicationId: this.applicationNumber() ?? undefined,
      loan,
      income,
      documents: { addressProof: '', idProof: '' },
    };
    return state;
  }

  /** Build loan.collateral object to match backend DTOs (file refs filled by multipart). */
  private buildCollateralForType(type: string): Record<string, unknown> | null {
    switch (type) {
      case 'auto_loan':
      case 'personal_loan_auto': {
        const v = this.collateralAutoForm.value;
        return {
          valuation: v.valuation,
          type: v.type || 'WHEELER_4',
          make: v.make,
          model: v.model,
          purchase_year: v.purchase_year,
          ownership_document: '', // set by backend from file part
        };
      }
      case 'home_loan':
      case 'personal_loan_property': {
        const v = this.collateralPropertyForm.value;
        return {
          valuation: v.valuation,
          property: {
            address: {
              addressLine1: v.addressLine1,
              addressLine2: v.addressLine2 || '',
              pincode: v.pincode,
              city: v.city,
              state: v.state,
            },
            area: v.area,
            legal_clearance: v.legal_clearance,
            property_documents: '', // set by backend from file part
          },
        };
      }
      case 'personal_loan_jewellery': {
        const v = this.collateralJewelleryForm.value;
        return {
          valuation: v.valuation,
          type: v.type || 'gold',
          weight: v.weight,
          purity: v.purity,
          documents: '', // set by backend from file part
        };
      }
      case 'personal_loan_securities': {
        const v = this.collateralSecuritiesForm.value;
        return {
          valuation: v.valuation,
          type: v.type || 'share',
          isin: v.isin,
          quantity: v.quantity,
          demat_account_number: v.demat_account_number,
          ownership_documents: '', // set by backend from file part
        };
      }
      default:
        return null;
    }
  }

  private validationsApplied = false;
  private applyValidationsToForm(v: LoanValidationsDto | undefined): void {
    if (!v || this.validationsApplied) return;
    this.validationsApplied = true;
    if (v.min_loan_amount != null) this.loanForm.get('loanAmount')?.addValidators(Validators.min(v.min_loan_amount));
    if (v.max_loan_amount != null) this.loanForm.get('loanAmount')?.addValidators(Validators.max(v.max_loan_amount));
    if (v.min_tenure_months != null) this.loanForm.get('loanTenure')?.addValidators(Validators.min(v.min_tenure_months));
    if (v.max_tenure_months != null) this.loanForm.get('loanTenure')?.addValidators(Validators.max(v.max_tenure_months));
  }

  saveState(): void {
    const type = this.loanType();
    if (!type) return;
    const state = this.buildState();
    this.customer.saveLoanApplicationState({
      loanApplicationId: this.applicationNumber() ?? undefined,
      loanType: type,
      stateJson: JSON.stringify(state),
    }).subscribe({
      next: (id) => this.applicationNumber.set(id),
      error: () => {},
    });
  }

  nextFromLoan(): void {
    this.loanForm.markAllAsTouched();
    if (this.loanForm.invalid) return;
    this.saveState();
    this.step.set(2);
  }

  nextFromIncome(): void {
    this.incomeSubmitAttempted.set(true);
    this.incomeForm.markAllAsTouched();
    if (this.incomeForm.invalid) return;
    this.saveState();
    this.incomeSubmitAttempted.set(false);
    this.step.set(this.collateralRequired() ? 4 : 3);
  }

  nextFromDocuments(): void {
    this.saveState();
    // Confirm step: 5 when collateral required, 4 when not
    this.step.set(this.collateralRequired() ? 5 : 4);
  }

  onFile(event: Event, partName: string): void {
    const input = event.target as HTMLInputElement;
    const files = input.files;
    if (!files?.length) return;
    if (files.length === 1) {
      this.fileMap[partName] = files[0];
    } else {
      this.fileMap[partName] = Array.from(files);
    }
  }

  submit(): void {
    this.submitting.set(true);
    const state = this.buildState();
    const hasFiles = Object.keys(this.fileMap).some((k) => this.fileMap[k] != null);
    const sub = hasFiles
      ? this.customer.applyLoanWithFiles(state, this.fileMap)
      : this.customer.applyLoan(JSON.stringify(state));

    sub.subscribe({
      next: (id) => {
        this.applicationNumber.set(id);
        this.submitSuccess.set(true);
        this.submitting.set(false);
      },
      error: () => {
        this.submitting.set(false);
      },
    });
  }
}
