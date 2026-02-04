import { Component, inject, computed } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ThemeService } from '../../services/theme.service';
import { LucideAngularModule } from 'lucide-angular';
import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, LucideAngularModule, NgbDropdownModule],
  templateUrl: './header.component.html',
  styleUrls: ['header.component.css']
})
export class HeaderComponent {
  auth = inject(AuthService);
  theme = inject(ThemeService);

  role = computed(() => this.auth.currentRole());

  isAdmin(): boolean {
    return this.role() === 'admin';
  }

  isPublic(): boolean {
    return !this.auth.isAuthenticated();
  }

  isCustomer(): boolean {
    return this.role() === 'customer';
  }

  isBank(): boolean {
    const r = this.role();
    return r === 'admin' || r === 'management' || r === 'loan_officer' || r === 'field_officer';
  }

  logoLink(): string {
    if (this.isAdmin()) return '/admin/dashboard';
    if (this.isCustomer()) return '/cust/dashboard';
    if (this.isBank() && this.role() !== 'admin' && this.role() !== 'management') return '/bank/tasks'
    return '/';
  }

  logoTitle(): string {
    return this.isAdmin() ? 'Loanverse Admin' : 'Loanverse';
  }

  /** Run logout after a tick so dropdown close doesn't prevent the click from firing. */
  logout(): void {
    // setTimeout(() => this.auth.logout(), 0);
    this.auth.logout();
  }
}
