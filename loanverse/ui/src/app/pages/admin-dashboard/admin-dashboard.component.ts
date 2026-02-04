import {
  Component,
  OnInit,
  inject,
  signal,
  computed,
  ChangeDetectionStrategy,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { NgbDropdownModule, NgbModal, NgbPaginationModule, NgbModalModule } from '@ng-bootstrap/ng-bootstrap';

import { AdminService } from '../../services/admin.service';
import { ToastService } from '../../services/toast.service';
import type {
  UserSummary,
  LogItem,
  GetUsersFilters,
  GetLogsFilters,
  AppConfig,
  LoanProductConfig,
  AddNewUserRequest,
  ModifyUserRequest,
} from '../../models/admin.model';

const PAGE_SIZE = 10;
const ROLES = ['admin', 'management', 'loan_officer', 'field_officer'] as const;

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    LucideAngularModule,
    NgbDropdownModule,
    NgbPaginationModule,
    NgbModalModule,
  ],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.scss'],
})
export class AdminDashboardComponent implements OnInit {
  private admin = inject(AdminService);
  private toast = inject(ToastService);
  private fb = inject(FormBuilder);
  private modal = inject(NgbModal);

  // Users
  users = signal<UserSummary[]>([]);
  usersTotal = signal(0);
  usersPage = signal(1);
  usersLoading = signal(false);
  userFilters = signal<GetUsersFilters>({});
  userSearchRole = signal<string>('');
  userSearchStatus = signal<boolean | ''>('');
  userSearchEmail = signal('');
  userSearchPhone = signal('');
  userSearchName = signal('');
  usersTotalPages = computed(() => Math.max(1, Math.ceil(this.usersTotal() / PAGE_SIZE)));

  // Logs
  logs = signal<LogItem[]>([]);
  logsTotal = signal(0);
  logsPage = signal(1);
  logsLoading = signal(false);
  logFilters = signal<GetLogsFilters>({});
  logSearchUserId = signal<string>('');
  logSearchAction = signal('');
  logSearchFrom = signal('');
  logSearchTo = signal('');
  logsTotalPages = computed(() => Math.max(1, Math.ceil(this.logsTotal() / PAGE_SIZE)));

  // Config
  config = signal<AppConfig | null>(null);
  configEtag = signal<string | null>(null);
  configLoading = signal(false);

  addUserForm: FormGroup;
  modifyUserForm: FormGroup;
  modifyingUserId: number | null = null;
  addUserLoading = false;
  modifyUserLoading = false;

  readonly pageSize = PAGE_SIZE;
  readonly roles = ROLES;

  constructor() {
    this.addUserForm = this.fb.group({
      firstName: ['', Validators.required],
      middleName: [''],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      role: ['loan_officer', Validators.required],
      status: [true],
      branchId: [null as number | null, Validators.required],
      empDesignation: ['', Validators.required],
    });
    this.modifyUserForm = this.fb.group({
      role: [''],
      status: [null as boolean | null],
      resetPassword: [false],
      branchId: [null as number | null],
      empDesignation: [''],
    });
  }

  ngOnInit(): void {
    this.loadUsers();
    this.loadLogs();
    this.loadConfig();
  }

  private loadUsers(): void {
    this.usersLoading.set(true);
    const f: GetUsersFilters = {};
    if (this.userSearchRole()) f.role = this.userSearchRole();
    if (this.userSearchStatus() !== '') f.status = this.userSearchStatus() as boolean;
    if (this.userSearchEmail().trim()) f.email = this.userSearchEmail().trim();
    if (this.userSearchPhone().trim()) f.phone = this.userSearchPhone().trim();
    if (this.userSearchName().trim()) f.name = this.userSearchName().trim();
    this.admin
      .getUsers({
        page: this.usersPage(),
        size: PAGE_SIZE,
        filters: Object.keys(f).length ? f : undefined,
      })
      .subscribe({
        next: (res) => {
          this.users.set(res.items);
          this.usersTotal.set(res.total);
          this.usersLoading.set(false);
        },
        error: () => this.usersLoading.set(false),
      });
  }

  onUsersPageChange(page: number): void {
    this.usersPage.set(page);
    this.loadUsers();
  }

  onUsersSearch(): void {
    this.usersPage.set(1);
    this.loadUsers();
  }

  openAddUser(content: unknown): void {
    this.addUserForm.reset({
      firstName: '',
      middleName: '',
      lastName: '',
      email: '',
      phone: '',
      password: '',
      role: 'loan_officer',
      status: true,
      branchId: null,
      empDesignation: '',
    });
    this.modal.open(content, { size: 'lg', scrollable: true, backdrop: 'static' }).result.catch(() => {});
  }

  submitAddUser(modalRef: { close: () => void }): void {
    if (this.addUserForm.invalid) {
      this.addUserForm.markAllAsTouched();
      return;
    }
    const v = this.addUserForm.value;
    const req: AddNewUserRequest = {
      user: {
        firstName: v.firstName,
        middleName: v.middleName || undefined,
        lastName: v.lastName,
        email: v.email,
        phone: v.phone,
        password: v.password,
        role: v.role,
        status: v.status,
      },
      bankEmployee: {
        branchId: Number(v.branchId),
        empDesignation: v.empDesignation,
      },
    };
    this.addUserLoading = true;
    this.admin.addNewUser(req).subscribe({
      next: () => {
        this.addUserLoading = false;
        modalRef.close();
        this.toast.show('success', 'User created');
        this.loadUsers();
      },
      error: () => (this.addUserLoading = false),
    });
  }

  openModifyUser(content: unknown, user: UserSummary): void {
    this.modifyingUserId = user.userId;
    this.modifyUserForm.reset({
      role: user.role,
      status: user.status,
      resetPassword: false,
      branchId: null,
      empDesignation: '',
    });
    this.modal.open(content, { size: 'lg', scrollable: true, backdrop: 'static' }).result.catch(() => {
      this.modifyingUserId = null;
    });
  }

  submitModifyUser(modalRef: { close: () => void }): void {
    const id = this.modifyingUserId;
    if (id == null) return;
    const v = this.modifyUserForm.value;
    const req: ModifyUserRequest = {
      userId: id,
      updates: {
        role: v.role || undefined,
        status: v.status !== null && v.status !== '' ? v.status : undefined,
        resetPassword: v.resetPassword || undefined,
        bankEmployee:
          v.branchId != null || (v.empDesignation && v.empDesignation.trim())
            ? { branchId: v.branchId ? Number(v.branchId) : undefined, empDesignation: v.empDesignation || undefined }
            : undefined,
      },
    };
    this.modifyUserLoading = true;
    this.admin.modifyUser(req).subscribe({
      next: () => {
        this.modifyUserLoading = false;
        modalRef.close();
        this.modifyingUserId = null;
        this.toast.show('success', 'User updated');
        this.loadUsers();
      },
      error: () => (this.modifyUserLoading = false),
    });
  }

  archiveUser(user: UserSummary): void {
    if (!confirm(`Archive user ${user.email}?`)) return;
    this.admin.archiveUser({ userId: user.userId }).subscribe({
      next: () => {
        this.toast.show('success', 'User archived');
        this.loadUsers();
      },
    });
  }

  private loadLogs(): void {
    this.logsLoading.set(true);
    const f: GetLogsFilters = {};
    const uid = this.logSearchUserId().trim();
    if (uid) f.userId = parseInt(uid, 10);
    if (this.logSearchAction().trim()) f.actionLike = this.logSearchAction().trim();
    if (this.logSearchFrom().trim()) f.from = this.logSearchFrom().trim();
    if (this.logSearchTo().trim()) f.to = this.logSearchTo().trim();
    this.admin
      .getLogs({
        page: this.logsPage(),
        size: PAGE_SIZE,
        filters: Object.keys(f).length ? f : undefined,
      })
      .subscribe({
        next: (res) => {
          this.logs.set(res.items);
          this.logsTotal.set(res.total);
          this.logsLoading.set(false);
        },
        error: () => this.logsLoading.set(false),
      });
  }

  onLogsPageChange(page: number): void {
    this.logsPage.set(page);
    this.loadLogs();
  }

  onLogsSearch(): void {
    this.logsPage.set(1);
    this.loadLogs();
  }

  private loadConfig(): void {
    this.configLoading.set(true);
    this.admin.getConfig().subscribe({
      next: (res) => {
        this.config.set(res.config);
        this.configEtag.set(res.etag);
        this.configLoading.set(false);
      },
      error: () => this.configLoading.set(false),
    });
  }

  editingConfigProductKey = signal<string | null>(null);
  configEditRates: { eblr_spread_bps?: number; floor_rate?: number; ceiling_rate?: number } = {};
  configEditValidations: Record<string, number | boolean | null> = {};
  configSaveLoading = false;

  openConfigEditModal(content: unknown, productKey: string): void {
    this.editingConfigProductKey.set(productKey);
    const product = this.getLoanProduct(productKey);
    if (product?.rates) {
      this.configEditRates = {
        eblr_spread_bps: product.rates.eblr_spread_bps,
        floor_rate: product.rates.floor_rate,
        ceiling_rate: product.rates.ceiling_rate,
      };
    } else {
      this.configEditRates = {};
    }
    if (product?.validations && typeof product.validations === 'object') {
      this.configEditValidations = { ...product.validations };
    } else {
      this.configEditValidations = {};
    }
    this.modal.open(content, { size: 'lg', scrollable: true }).result.catch(() => {
      this.editingConfigProductKey.set(null);
    });
  }

  getEditingConfigProductKey(): string {
    return this.editingConfigProductKey() ?? '';
  }

  saveConfigEdit(modal: { close: () => void }): void {
    const key = this.editingConfigProductKey();
    const cfg = this.config();
    if (!key || !cfg?.loan_products || typeof cfg.loan_products !== 'object') {
      modal.close();
      return;
    }
    const products = { ...cfg.loan_products } as Record<string, LoanProductConfig>;
    const current = products[key];
    if (current && typeof current === 'object') {
      products[key] = {
        ...current,
        rates: { ...current.rates, ...this.configEditRates },
        validations: {
          ...(current.validations as Record<string, number | boolean | null>),
          ...this.configEditValidations,
        } as Record<string, number | boolean | null>,
      };
    }
    const newConfig: AppConfig = { ...cfg, loan_products: products };
    this.configSaveLoading = true;
    const etag = this.configEtag();
    this.admin.updateConfig({ config: newConfig, ifMatch: etag ?? undefined }, etag ?? undefined).subscribe({
      next: () => {
        this.configSaveLoading = false;
        this.editingConfigProductKey.set(null);
        this.toast.show('success', 'Config updated');
        this.loadConfig();
        modal.close();
      },
      error: () => (this.configSaveLoading = false),
    });
  }

  getLoanProductKeys(): string[] {
    const cfg = this.config();
    const products = cfg?.loan_products;
    if (!products || typeof products !== 'object') return [];
    return Object.keys(products).filter((k) => typeof (products as Record<string, unknown>)[k] === 'object');
  }

  getLoanProduct(key: string): LoanProductConfig | null {
    const cfg = this.config();
    const products = cfg?.loan_products;
    if (!products || typeof products !== 'object') return null;
    const p = (products as Record<string, unknown>)[key];
    return (p && typeof p === 'object') ? (p as LoanProductConfig) : null;
  }

  formatConfigLabel(key: string): string {
    return key
      .split('_')
      .map((s) => s.charAt(0).toUpperCase() + s.slice(1))
      .join(' ');
  }

  formatDate(iso: string): string {
    if (!iso) return '—';
    try {
      const d = new Date(iso);
      return d.toLocaleString();
    } catch {
      return iso;
    }
  }
}
