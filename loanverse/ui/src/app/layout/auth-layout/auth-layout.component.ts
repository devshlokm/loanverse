import { Component, inject } from '@angular/core';
import { Router, RouterOutlet, RouterLink } from '@angular/router';
import { HeaderComponent } from '../../components/header/header.component';
import { FooterComponent } from '../../components/footer/footer.component';

@Component({
  selector: 'app-auth-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, HeaderComponent, FooterComponent],
  template: `
    <div class="auth-layout d-flex flex-column min-vh-100">
      <app-header />
      <div class="auth-layout-body flex-grow-1 d-flex align-items-center justify-content-center py-4">
        <div class="auth-layout-content w-100" [class.auth-layout-wide]="isWide()">
          <router-outlet />
        </div>
      </div>
      <app-footer />
    </div>
  `,
  styles: [
    `
      .auth-layout { background: var(--color-bg); }
      .auth-layout-body { background: var(--color-bg); }
      .auth-layout-content {
        max-width: 480px;
        margin: 0 auto;
        padding: 0 var(--space-4);
      }
      .auth-layout-content.auth-layout-wide { max-width: 800px; }
    `,
  ],
})
export class AuthLayoutComponent {
  private router = inject(Router);
  isWide(): boolean {
    return this.router.url.includes('/cust/register');
  }
}
