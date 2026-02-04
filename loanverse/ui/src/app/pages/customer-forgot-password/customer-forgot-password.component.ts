import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { CaptchaService } from '../../services/captcha.service';
import { ToastService } from '../../services/toast.service';
import { CaptchaBlockComponent } from '../../components/captcha-block/captcha-block.component';

@Component({
  selector: 'app-customer-forgot-password',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CaptchaBlockComponent],
  templateUrl: './customer-forgot-password.component.html',
})
export class CustomerForgotPasswordComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private captcha = inject(CaptchaService);
  private toast = inject(ToastService);
  private router = inject(Router);

  step: 'username' | 'otp' = 'username';
  form: FormGroup;
  otpForm: FormGroup;
  captchaImage: string | null = null;
  captchaValue = '';
  captchaLoading = false;
  submitLoading = false;
  username = '';

  constructor() {
    this.form = this.fb.group({
      username: ['', Validators.required],
    });
    this.otpForm = this.fb.group({
      otp: ['', [Validators.required, Validators.minLength(4)]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required],
    });
  }

  ngOnInit(): void {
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

  sendOtp(): void {
    if (this.form.invalid || !this.captchaValue.trim()) {
      this.form.markAllAsTouched();
      if (!this.captchaValue.trim()) this.toast.show('warning', 'Enter captcha');
      return;
    }
    this.username = this.form.value.username.trim();
    this.submitLoading = true;
    this.auth.forgotPasswordSendOtp(this.username, this.captchaValue.trim()).subscribe({
      next: () => {
        this.submitLoading = false;
        this.step = 'otp';
        this.loadCaptcha();
        this.toast.show('success', 'OTP sent');
      },
      error: () => {
        this.submitLoading = false;
        this.loadCaptcha();
      },
    });
  }

  resetPassword(): void {
    if (this.otpForm.invalid || !this.captchaValue.trim()) {
      this.otpForm.markAllAsTouched();
      if (!this.captchaValue.trim()) this.toast.show('warning', 'Enter captcha');
      return;
    }
    const { otp, password, confirmPassword } = this.otpForm.value;
    if (password !== confirmPassword) {
      this.toast.show('warning', 'Passwords do not match');
      return;
    }
    this.submitLoading = true;
    this.auth
      .forgotPasswordVerifyOtp({
        username: this.username,
        captchaValue: this.captchaValue.trim(),
        otp,
        password,
      })
      .subscribe({
        next: () => {
          this.submitLoading = false;
          this.toast.show('success', 'Password reset. Please sign in.');
          this.router.navigate(['/cust/signin']);
        },
        error: () => {
          this.submitLoading = false;
          this.loadCaptcha();
        },
      });
  }

  back(): void {
    this.step = 'username';
    this.otpForm.reset();
  }
}
