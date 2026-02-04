import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BankService } from '../../services/bank.service';
import { AuthService } from '../../services/auth.service';
import {
  Task,
  TaskType,
  LoanTaskData,
  FieldTaskResponseDto,
  AuctionTaskData,
} from '../../models/bank.model';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import { LoanTaskViewComponent } from './loan-task-view.component';
import { FieldTaskViewComponent } from './field-task-view.component';
import { AuctionTaskViewComponent } from './auction-task-view.component';

@Component({
  selector: 'app-task-detail',
  standalone: true,
  imports: [
    RouterLink,
    PageHeaderComponent,
    LoanTaskViewComponent,
    FieldTaskViewComponent,
    AuctionTaskViewComponent,
  ],
  template: `
    <div class="task-detail animate-slide-up">
      <app-page-header [title]="headerTitle()" [backLink]="'/bank/tasks'" />

      @if (loading()) {
        <div class="task-detail-loading">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading task…
        </div>
      } @else if (error()) {
        <div class="task-detail-error" role="alert">
          Could not load task. <a routerLink="/bank/tasks">Back to tasks</a>
        </div>
      } @else {
        @if (task(); as t) {
          @switch (t.type) {
            @case ('loan_application') {
              @if (loanTaskData(); as data) {
                <app-loan-task-view [data]="data" [task]="t" />
              } @else {
                <div class="task-detail-loading">Loading loan task details…</div>
              }
            }
            @case ('field_task') {
              @if (fieldTaskData(); as data) {
                <app-field-task-view [data]="data" [taskId]="t.taskId" />
              } @else {
                <div class="task-detail-loading">Loading field task details…</div>
              }
            }
            @case ('auction_application') {
              @if (auctionTaskData(); as data) {
                <app-auction-task-view [data]="data" [task]="t" />
              } @else {
                <div class="task-detail-loading">Loading auction task details…</div>
              }
            }
            @default {
              <div class="task-detail-unknown">Unknown task type: {{ t.type }}</div>
            }
          }
        }
      }
    </div>
  `,
  styles: [`
    .task-detail-loading,
    .task-detail-error,
    .task-detail-unknown {
      padding: var(--space-6);
      text-align: center;
      color: var(--color-text-muted);
      background: var(--glass-bg);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-lg);
    }
    .task-detail-error a { color: var(--color-primary-500); }
  `],
})
export class TaskDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private bank = inject(BankService);
  private auth = inject(AuthService);

  task = signal<Task | null>(null);
  loanTaskData = signal<LoanTaskData | null>(null);
  fieldTaskData = signal<FieldTaskResponseDto | null>(null);
  auctionTaskData = signal<AuctionTaskData | null>(null);
  loading = signal(true);
  error = signal(false);

  headerTitle = computed(() => {
    const t = this.task();
    if (!t) return 'Task';
    const typeLabel = (t.type as string).replace(/_/g, ' ').replace(/\b\w/g, c => c.toUpperCase());
    return `Task #${t.taskId} – ${typeLabel}`;
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    const taskId = id ? Number(id) : NaN;
    if (!Number.isFinite(taskId)) {
      this.error.set(true);
      this.loading.set(false);
      return;
    }
    this.loading.set(true);
    this.error.set(false);
    this.bank.getTask(taskId).subscribe({
      next: (t) => {
        this.task.set(t);
        this.loading.set(false);
        this.loadDetails(t.taskId, t.type);
      },
      error: () => {
        this.task.set(null);
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  private loadDetails(taskId: number, type: TaskType): void {
    switch (type) {
      case 'loan_application':
        this.bank.getLoanTask(taskId).subscribe({
          next: (data) => this.loanTaskData.set(data),
          error: () => this.loanTaskData.set(null),
        });
        break;
      case 'field_task':
        this.bank.getFieldTask(taskId).subscribe({
          next: (data) => this.fieldTaskData.set(data),
          error: () => this.fieldTaskData.set(null),
        });
        break;
      case 'auction_application':
        this.bank.getAuctionTask(taskId).subscribe({
          next: (data) => this.auctionTaskData.set(data),
          error: () => this.auctionTaskData.set(null),
        });
        break;
    }
  }
}
