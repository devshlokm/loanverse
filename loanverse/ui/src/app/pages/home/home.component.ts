import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgbAlertModule } from '@ng-bootstrap/ng-bootstrap';
import { ThemeService } from '../../services/theme.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, NgbAlertModule],
  template: `
    <div class="container py-4 animate-slide-up">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <h1 class="h2 mb-0">Loanverse</h1>
        <button
          type="button"
          class="btn btn-outline-primary btn-sm"
          (click)="theme.toggleTheme()"
        >
          {{ theme.isDark() ? 'Light' : 'Dark' }} mode
        </button>
      </div>
      <div class="glass-card">
        <ngb-alert type="info" [dismissible]="false" class="mb-0">
          <h4 class="alert-heading">Welcome</h4>
          <p class="mb-0">Use the links below when pages are ready.</p>
          <hr />
          <a routerLink="/cust/signin" class="alert-link">Customer sign in</a> ·
          <a routerLink="/bank/signin" class="alert-link">Bank sign in</a>
        </ngb-alert>
      </div>
    </div>
  `,
})
export class HomeComponent {
  theme = inject(ThemeService);
}
