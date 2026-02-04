import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import { AuthService } from '../../../services/auth.service';

const TASK_DASHBOARD_ROLES = ['loan_officer', 'field_officer'];

@Component({
  selector: 'app-bank-dashboard',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  template: `
    <div class="container py-4">
      <h2 class="mb-4 animate-slide-up">Bank dashboard</h2>
      <div class="row g-4 stagger-children">
        <div class="col-md-6 col-lg-4">
          <div class="glass-card dashboard-card h-100 p-4">
            <lucide-icon name="list-checks" [size]="32" class="dashboard-card-icon mb-2"></lucide-icon>
            <h3 class="h5 mt-2">Tasks</h3>
            <p class="small text-muted mb-0">View and assign tasks.</p>
            <a routerLink="/bank/tasks" class="btn btn-sm btn-primary mt-3">View tasks</a>
          </div>
        </div>
        <div class="col-md-6 col-lg-4">
          <div class="glass-card dashboard-card h-100 p-4">
            <lucide-icon name="wallet" [size]="32" class="dashboard-card-icon mb-2"></lucide-icon>
            <h3 class="h5 mt-2">Loans</h3>
            <p class="small text-muted mb-0">Filter, search and view loan details.</p>
            <a routerLink="/bank/loans" class="btn btn-sm btn-primary mt-3">View loans</a>
          </div>
        </div>
        <div class="col-md-6 col-lg-4">
          <div class="glass-card dashboard-card h-100 p-4">
            <lucide-icon name="file-check" [size]="32" class="dashboard-card-icon mb-2"></lucide-icon>
            <h3 class="h5 mt-2">Collateral</h3>
            <p class="small text-muted mb-0">Manage collateral, issue and download NOC.</p>
            <a routerLink="/bank/collateral" class="btn btn-sm btn-primary mt-3">View collateral</a>
          </div>
        </div>
        <div class="col-md-6 col-lg-4">
          <div class="glass-card dashboard-card h-100 p-4">
            <lucide-icon name="gavel" [size]="32" class="dashboard-card-icon mb-2"></lucide-icon>
            <h3 class="h5 mt-2">Auctions</h3>
            <p class="small text-muted mb-0">Schedule and manage auctions.</p>
            <a routerLink="/bank/auctions" class="btn btn-sm btn-primary mt-3">View auctions</a>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      .dashboard-card {
        transition: transform var(--duration-fast) var(--ease-out), box-shadow var(--duration-fast) var(--ease-out);
      }
      .dashboard-card:hover {
        transform: translateY(-4px);
        box-shadow: var(--glass-shadow);
      }
      .dashboard-card-icon { color: var(--color-primary-500); }
      [data-theme='dark'] .dashboard-card-icon { color: var(--color-primary-400); }
    `,
  ],
})
export class BankDashboardComponent implements OnInit {
  private router = inject(Router);
  private auth = inject(AuthService);

  ngOnInit(): void {
    const role = this.auth.currentRole();
    if (role && TASK_DASHBOARD_ROLES.includes(role)) {
      this.router.navigate(['/bank/tasks'], { replaceUrl: true });
    }
  }
}
