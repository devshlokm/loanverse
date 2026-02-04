import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderComponent } from '../../components/header/header.component';
import { FooterComponent } from '../../components/footer/footer.component';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, HeaderComponent, FooterComponent],
  template: `
    <div class="admin-layout d-flex flex-column min-vh-100">
      <app-header />
      <main class="admin-layout-content flex-grow-1 container-fluid py-4">
        <router-outlet />
      </main>
      <app-footer />
    </div>
  `,
  styles: [`
    .admin-layout-content {
      animation: fadeIn 0.2s ease-out;
    }
  `],
})
export class AdminLayoutComponent {}
