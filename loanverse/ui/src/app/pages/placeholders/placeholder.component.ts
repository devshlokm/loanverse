import { Component, inject, computed } from '@angular/core';
import { Router } from '@angular/router';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';

@Component({
  selector: 'app-placeholder',
  standalone: true,
  imports: [PageHeaderComponent],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header title="Page coming soon" [backLink]="backLink()" />
      <p class="text-muted mb-0">This section is under development.</p>
    </div>
  `,
})
export class PlaceholderComponent {
  private router = inject(Router);
  backLink = computed(() =>
    this.router.url.startsWith('/cust') ? '/cust/dashboard' : '/bank/dashboard'
  );
}
