import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { UserProfileDto } from '../../models/customer.model';
import { LucideAngularModule } from 'lucide-angular';
import { PageHeaderComponent } from '../../components/page-header/page-header.component';

@Component({
  selector: 'app-customer-profile',
  standalone: true,
  imports: [RouterLink, LucideAngularModule, PageHeaderComponent],
  template: `
    <div class="container py-4 animate-slide-up">
      <app-page-header title="Profile" backLink="/cust/dashboard" />

      @if (loading()) {
        <div class="glass-card py-5 text-center text-muted">
          <span class="spinner-border spinner-border-sm me-2" role="status"></span>
          Loading profile…
        </div>
      } @else if (error()) {
        <div class="alert alert-danger" role="alert">
          Could not load profile. Please try again.
        </div>
      } @else if (p) {
        <div class="row g-4">
          <div class="col-lg-6">
            <div class="glass-card h-100">
              <h3 class="h5 mb-3 fw-semibold">Personal details</h3>
              <dl class="row mb-0">
                <dt class="col-sm-4 text-muted small">Name</dt>
                <dd class="col-sm-8">{{ fullName(p) }}</dd>
                <dt class="col-sm-4 text-muted small">Email</dt>
                <dd class="col-sm-8">{{ p.email }}</dd>
                <dt class="col-sm-4 text-muted small">Phone</dt>
                <dd class="col-sm-8">{{ p.phone }}</dd>
                @if (p.dateOfBirth) {
                  <dt class="col-sm-4 text-muted small">Date of birth</dt>
                  <dd class="col-sm-8">{{ p.dateOfBirth }}</dd>
                }
                @if (p.pan) {
                  <dt class="col-sm-4 text-muted small">PAN</dt>
                  <dd class="col-sm-8">{{ p.pan }}</dd>
                }
                @if (p.aadhar) {
                  <dt class="col-sm-4 text-muted small">Aadhar</dt>
                  <dd class="col-sm-8">{{ p.aadhar }}</dd>
                }
              </dl>
            </div>
          </div>
          <div class="col-lg-6">
            <div class="glass-card h-100">
              <h3 class="h5 mb-3 fw-semibold">Address</h3>
              @if (p.addressLine1 || p.city) {
                <p class="mb-1">{{ p.addressLine1 }}</p>
                @if (p.addressLine2) {
                  <p class="mb-1">{{ p.addressLine2 }}</p>
                }
                <p class="mb-0 text-muted small">
                  {{ addressLine(p) }}{{ p.pincode ? ' ' + p.pincode : '' }}
                </p>
              } @else {
                <p class="text-muted mb-0">No address on file.</p>
              }
            </div>
          </div>
        </div>
      }
    </div>
  `,
  styles: [],
})
export class CustomerProfileComponent implements OnInit {
  private customer = inject(CustomerService);

  profile = signal<UserProfileDto | null>(null);
  loading = signal(true);
  error = signal(false);

  /** Profile for template when not loading and no error (used in @else if (p)). */
  get p(): UserProfileDto | null {
    return this.profile();
  }

  ngOnInit(): void {
    this.customer.getUser().subscribe({
      next: (data) => {
        this.profile.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  fullName(p: UserProfileDto): string {
    const parts = [p.firstName, p.middleName, p.lastName].filter((x) => !!x);
    return parts.join(' ') || '—';
  }

  addressLine(p: UserProfileDto): string {
    const parts = [p.city, p.state].filter((x) => !!x);
    return parts.join(', ') || '';
  }
}
