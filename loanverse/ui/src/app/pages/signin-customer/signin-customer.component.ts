import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { CaptchaService } from '../../services/captcha.service';
import { ToastService } from '../../services/toast.service';
import { CaptchaBlockComponent } from '../../components/captcha-block/captcha-block.component';

@Component({
  selector: 'app-signin-customer',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CaptchaBlockComponent],
  templateUrl: './signin-customer.component.html',
  styleUrl: './signin-customer.component.scss',
})
export class SigninCustomerComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private captcha = inject(CaptchaService);
  private toast = inject(ToastService);
  private router = inject(Router);

  step: 'credentials' | 'otp' = 'credentials';
  form: FormGroup;
  otpForm: FormGroup;
  captchaImage: string | null = null;
  captchaValue = '';
  captchaLoading = false;
  submitLoading = false;

  constructor() {
    this.form = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required],
    });
    this.otpForm = this.fb.group({
      otp: ['', [Validators.required, Validators.minLength(4)]],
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
    const { username, password } = this.form.value;
    this.submitLoading = true;
    this.auth.loginCustomerSendOtp(username.trim(), password, this.captchaValue.trim()).subscribe({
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

  verifyOtp(): void {
    if (this.otpForm.invalid || !this.captchaValue.trim()) {
      this.otpForm.markAllAsTouched();
      return;
    }
    const { username, password } = this.form.value;
    const otp = this.otpForm.value.otp!;
    this.submitLoading = true;
    this.auth
      .loginCustomerVerifyOtp(username.trim(), password, otp, this.captchaValue.trim())
      .subscribe({
        next: () => {
          this.submitLoading = false;
          this.toast.show('success', 'Signed in');
          this.auth.redirectAfterLogin();
        },
        error: () => {
          this.submitLoading = false;
          this.loadCaptcha();
        },
      });
  }

  back(): void {
    this.step = 'credentials';
    this.otpForm.reset();
  }
}
