import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { BankService } from '../../services/bank.service';
import { AuthService } from '../../services/auth.service';
import { Task, TaskType } from '../../models/bank.model';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';
import { LucideAngularModule } from 'lucide-angular';

const TASK_DASHBOARD_ROLES = ['loan_officer', 'field_officer'];

@Component({
  selector: 'app-tasks-page',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, LucideAngularModule, DecimalPipe, DatePipe],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header title="My tasks" [backLink]="tasksBackLink()" />

      @if (loading()) {
        <div class="tasks-loading">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading tasks…
        </div>
      } @else if (error()) {
        <div class="tasks-error" role="alert">
          Could not load tasks. Please try again.
        </div>
      } @else if (tasks().length === 0) {
        <div class="tasks-empty">
          No tasks assigned to you.
        </div>
      } @else {
        <div class="tasks-table-wrap">
          <table class="tasks-table">
            <thead>
              <tr>
                <th>Task</th>
                <th>Type</th>
                <th>Status</th>
                <th>Due date</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (task of tasks(); track task.taskId) {
                <tr>
                  <td>
                    <a [routerLink]="['/bank/task', task.taskId]" class="tasks-link">#{{ task.taskId }}</a>
                  </td>
                  <td>
                    <span class="tasks-type-badge">{{ formatTaskType(task.type) }}</span>
                  </td>
                  <td>
                    <span class="tasks-status" [class.tasks-status-open]="task.status === 'open'" [class.tasks-status-other]="task.status !== 'open'">
                      {{ task.status }}
                    </span>
                  </td>
                  <td class="tasks-due">{{ task.dueDate | date:'mediumDate' }}</td>
                  <td>
                    <a [routerLink]="['/bank/task', task.taskId]" class="tasks-link tasks-link-action">View →</a>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        @if (totalPages() > 1) {
          <nav class="tasks-pagination">
            <button
              type="button"
              class="tasks-pagination-btn"
              [disabled]="page() <= 0"
              (click)="prevPage()"
            >
              Previous
            </button>
            <span class="tasks-pagination-info">Page {{ page() + 1 }} of {{ totalPages() }}</span>
            <button
              type="button"
              class="tasks-pagination-btn"
              [disabled]="page() >= totalPages() - 1"
              (click)="nextPage()"
            >
              Next
            </button>
          </nav>
        }
      }
    </div>
  `,
  styles: [`
    .tasks-loading,
    .tasks-empty {
      padding: var(--space-8) var(--space-4);
      text-align: center;
      color: var(--color-text-muted);
      background: var(--glass-bg);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-lg);
      backdrop-filter: blur(var(--glass-blur));
    }
    .tasks-error {
      padding: var(--space-4);
      color: var(--color-danger);
      background: var(--color-bg-elevated);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-lg);
    }
    .tasks-table-wrap {
      overflow-x: auto;
      background: var(--glass-bg);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-lg);
      backdrop-filter: blur(var(--glass-blur));
    }
    .tasks-table {
      width: 100%;
      border-collapse: collapse;
      color: var(--color-text);
    }
    .tasks-table th {
      text-align: left;
      padding: var(--space-3) var(--space-4);
      font-size: var(--font-size-sm);
      font-weight: var(--font-weight-semibold);
      color: var(--color-text-muted);
      border-bottom: 1px solid var(--color-border);
      background: var(--color-neutral-100);
    }
    [data-theme='dark'] .tasks-table th {
      background: var(--color-neutral-200);
    }
    .tasks-table td {
      padding: var(--space-3) var(--space-4);
      border-bottom: 1px solid var(--color-border);
      font-size: var(--font-size-sm);
    }
    .tasks-table tbody tr {
      transition: background-color var(--duration-fast) var(--ease-out);
    }
    .tasks-table tbody tr:hover {
      background: var(--color-neutral-100);
    }
    [data-theme='dark'] .tasks-table tbody tr:hover {
      background: var(--color-neutral-200);
    }
    .tasks-table tbody tr:last-child td {
      border-bottom: none;
    }
    .tasks-link {
      color: var(--color-primary-500);
      text-decoration: none;
      font-weight: var(--font-weight-medium);
      transition: color var(--duration-fast) var(--ease-out);
    }
    .tasks-link:hover {
      color: var(--color-primary-600);
    }
    [data-theme='dark'] .tasks-link:hover {
      color: var(--color-primary-400);
    }
    .tasks-link-action {
      white-space: nowrap;
    }
    .tasks-type-badge {
      display: inline-block;
      padding: var(--space-1) var(--space-2);
      font-size: var(--font-size-xs);
      font-weight: var(--font-weight-medium);
      color: var(--color-text);
      background: var(--color-neutral-200);
      border-radius: var(--radius-sm);
    }
    [data-theme='dark'] .tasks-type-badge {
      background: var(--color-neutral-300);
      color: var(--color-text);
    }
    .tasks-status {
      display: inline-block;
      padding: var(--space-1) var(--space-2);
      font-size: var(--font-size-xs);
      font-weight: var(--font-weight-medium);
      border-radius: var(--radius-sm);
    }
    .tasks-status-open {
      color: var(--color-primary-700);
      background: var(--color-primary-100);
    }
    [data-theme='dark'] .tasks-status-open {
      color: var(--color-primary-200);
      background: var(--color-primary-900);
    }
    .tasks-status-other {
      color: var(--color-text-muted);
      background: var(--color-neutral-200);
    }
    [data-theme='dark'] .tasks-status-other {
      background: var(--color-neutral-300);
      color: var(--color-text);
    }
    .tasks-due {
      color: var(--color-text-muted);
    }
    .tasks-pagination {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: var(--space-4);
      gap: var(--space-3);
    }
    .tasks-pagination-info {
      font-size: var(--font-size-sm);
      color: var(--color-text-muted);
    }
    .tasks-pagination-btn {
      padding: var(--space-2) var(--space-3);
      font-size: var(--font-size-sm);
      color: var(--color-text);
      background: var(--color-bg-elevated);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-md);
      cursor: pointer;
      transition: color var(--duration-fast) var(--ease-out), background-color var(--duration-fast) var(--ease-out), border-color var(--duration-fast) var(--ease-out);
    }
    .tasks-pagination-btn:hover:not(:disabled) {
      background: var(--color-neutral-100);
      border-color: var(--color-neutral-300);
    }
    [data-theme='dark'] .tasks-pagination-btn:hover:not(:disabled) {
      background: var(--color-neutral-200);
    }
    .tasks-pagination-btn:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  `],
})
export class TasksPageComponent implements OnInit {
  private bank = inject(BankService);
  private auth = inject(AuthService);

  /** Show back link only for admin/management; hide for loan_officer and field_officer (tasks are their dashboard) */
  tasksBackLink = computed(() => {
    const role = this.auth.currentRole();
    if (role && TASK_DASHBOARD_ROLES.includes(role)) return null;
    return '/bank/dashboard';
  });

  tasks = signal<Task[]>([]);
  loading = signal(true);
  error = signal(false);
  page = signal(0);
  totalPages = signal(0);
  private pageSize = 20;

  ngOnInit(): void {
    this.loadTasks();
  }

  private loadTasks(): void {
    this.loading.set(true);
    this.error.set(false);
    this.bank.getTasks({ page: this.page(), size: this.pageSize }).subscribe({
      next: (res) => {
        this.tasks.set(res.content ?? []);
        this.totalPages.set(res.totalPages ?? 0);
        this.loading.set(false);
      },
      error: () => {
        this.tasks.set([]);
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  prevPage(): void {
    if (this.page() > 0) {
      this.page.update((p) => p - 1);
      this.loadTasks();
    }
  }

  nextPage(): void {
    if (this.page() < this.totalPages() - 1) {
      this.page.update((p) => p + 1);
      this.loadTasks();
    }
  }

  formatTaskType(type: TaskType): string {
    return type.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
  }
}
