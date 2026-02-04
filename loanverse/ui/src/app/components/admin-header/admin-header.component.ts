import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ThemeService } from '../../services/theme.service';
import { LucideAngularModule } from 'lucide-angular';
import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-admin-header',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, NgbDropdownModule],
  template: `
    <header class="admin-header glass">
      <div class="container-fluid d-flex align-items-center justify-content-between py-2 px-4">
        <a routerLink="/admin/dashboard" class="admin-logo d-flex align-items-center gap-2 text-decoration-none">
          <lucide-icon name="landmark" [size]="28" class="logo-icon"></lucide-icon>
          <span class="fw-semibold">Loanverse Admin</span>
        </a>

        <nav class="d-flex align-items-center gap-1">
          <button type="button" class="nav-btn icon-only" [attr.aria-label]="'Notifications'">
            <lucide-icon name="bell" [size]="20"></lucide-icon>
          </button>
          <button type="button" class="nav-btn theme-toggle" (click)="theme.toggleTheme()"
            [attr.aria-label]="theme.isDark() ? 'Switch to light' : 'Switch to dark'">
            @if (theme.isDark()) {
              <lucide-icon name="sun" [size]="18"></lucide-icon>
            } @else {
              <lucide-icon name="moon" [size]="18"></lucide-icon>
            }
          </button>
          <div ngbDropdown placement="bottom-end" class="d-inline-block">
            <button type="button" class="nav-btn icon-only" id="adminProfileDropdown" ngbDropdownToggle
              [attr.aria-label]="'Profile menu'">
              <lucide-icon name="user-circle" [size]="22"></lucide-icon>
            </button>
            <div ngbDropdownMenu aria-labelledby="adminProfileDropdown" class="dropdown-menu-end">
              <button type="button" ngbDropdownItem (click)="auth.logout()">Logout</button>
            </div>
          </div>
        </nav>
      </div>
    </header>
  `,
  styles: [`
    .admin-header {
      position: sticky;
      top: 0;
      z-index: var(--z-sticky, 1000);
      border-bottom: 1px solid var(--glass-border, rgba(0,0,0,.08));
    }
    [data-theme='dark'] .admin-header { border-bottom-color: rgba(255,255,255,.1); }
    .admin-logo {
      color: var(--color-primary-600);
      font-size: 1.125rem;
    }
    [data-theme='dark'] .admin-logo { color: var(--color-primary-400); }
    .logo-icon { color: var(--color-primary-500); }
    [data-theme='dark'] .logo-icon { color: var(--color-primary-400); }
    .nav-btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 0.5rem 0.75rem;
      border-radius: 0.5rem;
      color: var(--color-text-muted);
      border: none;
      background: transparent;
      cursor: pointer;
      transition: color 0.15s, background-color 0.15s;
    }
    .nav-btn:hover { color: var(--color-text); background: var(--color-neutral-100); }
    [data-theme='dark'] .nav-btn:hover { color: var(--color-text); background: var(--color-neutral-200); }
    .nav-btn.icon-only { padding: 0.5rem; }
  `],
})
export class AdminHeaderComponent {
  auth = inject(AuthService);
  theme = inject(ThemeService);
}
