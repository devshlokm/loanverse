import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-bank-reset-password',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './bank-reset-password.component.html',
})
export class BankResetPasswordComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private toast = inject(ToastService);
  private router = inject(Router);

  form: FormGroup;
  submitLoading = false;

  constructor() {
    this.form = this.fb.group({
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required],
    });
  }

  reset(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { newPassword, confirmPassword } = this.form.value;
    if (newPassword !== confirmPassword) {
      this.toast.show('warning', 'Passwords do not match');
      return;
    }
    this.submitLoading = true;
    this.auth.bankResetPassword(newPassword).subscribe({
      next: () => {
        this.submitLoading = false;
        this.toast.show('success', 'Password updated.');
        this.router.navigate(['/bank/dashboard']);
      },
      error: () => (this.submitLoading = false),
    });
  }
}
