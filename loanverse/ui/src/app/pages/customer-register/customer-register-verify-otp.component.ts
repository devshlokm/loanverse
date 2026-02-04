import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { CaptchaService } from '../../services/captcha.service';
import { ToastService } from '../../services/toast.service';
import { CaptchaBlockComponent } from '../../components/captcha-block/captcha-block.component';
import {
  RegisterVerifyOtpRequest,
  RegisterUserDto,
  RegisterCustomerProfileDto,
} from '../../models/auth.model';

@Component({
  selector: 'app-customer-register-verify-otp',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CaptchaBlockComponent],
  templateUrl: './customer-register-verify-otp.component.html',
})
export class CustomerRegisterVerifyOtpComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private captcha = inject(CaptchaService);
  private toast = inject(ToastService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  form: FormGroup;
  captchaImage: string | null = null;
  captchaLoading = false;
  captchaValue = '';
  submitLoading = false;
  user: RegisterUserDto | null = null;
  customerProfile: RegisterCustomerProfileDto | null = null;

  constructor() {
    this.form = this.fb.group({
      emailOtp: ['', [Validators.required, Validators.minLength(4)]],
      phoneOtp: ['', [Validators.required, Validators.minLength(4)]],
    });
  }

  ngOnInit(): void {
    const state = history.state;
    this.user = state?.user ?? null;
    this.customerProfile = state?.customerProfile ?? null;
    if (!this.user || !this.customerProfile) {
      this.toast.show('warning', 'Session expired. Please start registration again.');
      this.router.navigate(['/cust/register']);
      return;
    }
    this.loadCaptcha();
  }

  loadCaptcha(): void {
    this.captchaLoading = true;
    this.captcha.getCaptcha().subscribe({
      next: (r) => {
        this.captchaImage = r.imageBase64;
        this.captchaLoading = false;
        this.captchaValue = '';
      },
      error: () => {
        this.captchaLoading = false;
        this.toast.show('error', 'Failed to load captcha');
      },
    });
  }

  verify(): void {
    if (this.form.invalid || !this.user || !this.customerProfile || !this.captchaValue.trim()) {
      this.form.markAllAsTouched();
      if (!this.captchaValue.trim()) this.toast.show('warning', 'Enter captcha');
      return;
    }
    const body: RegisterVerifyOtpRequest = {
      captchaValue: this.captchaValue.trim(),
      user: this.user,
      customerProfile: this.customerProfile,
      emailOtp: this.form.value.emailOtp,
      phoneOtp: this.form.value.phoneOtp,
    };
    this.submitLoading = true;
    this.auth.registerVerifyOtp(body).subscribe({
      next: () => {
        this.submitLoading = false;
        this.toast.show('success', 'Registration successful. Please sign in.');
        this.router.navigate(['/cust/signin']);
      },
      error: () => {
        this.submitLoading = false;
        this.loadCaptcha();
      },
    });
  }
}
