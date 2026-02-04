// import { Component, inject, OnInit } from '@angular/core';
// import { Router, RouterLink } from '@angular/router';
// import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
// import { AuthService } from '../../services/auth.service';
// import { CaptchaService } from '../../services/captcha.service';
// import { ToastService } from '../../services/toast.service';
// import { CaptchaBlockComponent } from '../../components/captcha-block/captcha-block.component';
// import {
//   RegisterSendOtpRequest,
//   RegisterUserDto,
//   RegisterCustomerProfileDto,
//   RegisterAddressDto,
// } from '../../models/auth.model';

// @Component({
//   selector: 'app-customer-register-send-otp',
//   standalone: true,
//   imports: [ReactiveFormsModule, RouterLink, CaptchaBlockComponent],
//   templateUrl: './customer-register-send-otp.component.html',
// })
// export class CustomerRegisterSendOtpComponent implements OnInit {
//   private fb = inject(FormBuilder);
//   private auth = inject(AuthService);
//   private captcha = inject(CaptchaService);
//   private toast = inject(ToastService);
//   private router = inject(Router);

//   form: FormGroup;
//   captchaImage: string | null = null;
//   captchaLoading = false;
//   captchaValue = '';
//   submitLoading = false;

//   constructor() {
//     this.form = this.fb.group({
//       firstName: ['', Validators.required],
//       middleName: [''],
//       lastName: ['', Validators.required],
//       email: ['', [Validators.required, Validators.email]],
//       phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
//       password: ['', [Validators.required, Validators.minLength(8)]],
//       dateOfBirth: ['', Validators.required],
//       pan: ['', [Validators.required, Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]$/)]],
//       aadhar: ['', [Validators.required, Validators.pattern(/^[0-9]{12}$/)]],
//       addressLine1: ['', Validators.required],
//       addressLine2: [''],
//       pincode: ['', [Validators.required, Validators.pattern(/^[0-9]{6}$/)]],
//       city: ['', Validators.required],
//       state: ['', Validators.required],
//     });
//   }

//   ngOnInit(): void {
//     this.loadCaptcha();
//   }

//   loadCaptcha(): void {
//     this.captchaLoading = true;
//     this.captcha.getCaptcha().subscribe({
//       next: (r) => {
//         this.captchaImage = r.imageBase64;
//         this.captchaLoading = false;
//         this.captchaValue = '';
//       },
//       error: () => {
//         this.captchaLoading = false;
//         this.toast.show('error', 'Failed to load captcha');
//       },
//     });
//   }

//   sendOtp(): void {
//     if (this.form.invalid || !this.captchaValue.trim()) {
//       this.form.markAllAsTouched();
//       if (!this.captchaValue.trim()) this.toast.show('warning', 'Enter captcha');
//       return;
//     }
//     const v = this.form.value;
//     const body: RegisterSendOtpRequest = {
//       captchaValue: this.captchaValue.trim(),
//       user: {
//         firstName: v.firstName,
//         middleName: v.middleName || undefined,
//         lastName: v.lastName,
//         email: v.email,
//         phone: v.phone,
//         password: v.password,
//       } as RegisterUserDto,
//       customerProfile: {
//         dateOfBirth: v.dateOfBirth,
//         pan: v.pan,
//         aadhar: v.aadhar,
//         address: {
//           addressLine1: v.addressLine1,
//           addressLine2: v.addressLine2 || undefined,
//           pincode: v.pincode,
//           city: v.city,
//           state: v.state,
//         } as RegisterAddressDto,
//       } as RegisterCustomerProfileDto,
//     };
//     this.submitLoading = true;
//     this.auth.registerSendOtp(body).subscribe({
//       next: () => {
//         this.submitLoading = false;
//         this.toast.show('success', 'OTP sent to your email and phone');
//         this.router.navigate(['/cust/register/verify'], {
//           state: {
//             registerSendOtp: body,
//             user: body.user,
//             customerProfile: body.customerProfile,
//           },
//         });
//       },
//       error: () => {
//         this.submitLoading = false;
//         this.loadCaptcha();
//       },
//     });
//   }
// }

import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
  AbstractControl,
  ValidationErrors,
} from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { CaptchaService } from '../../services/captcha.service';
import { ToastService } from '../../services/toast.service';
import { CaptchaBlockComponent } from '../../components/captcha-block/captcha-block.component';
import {
  RegisterSendOtpRequest,
  RegisterUserDto,
  RegisterCustomerProfileDto,
  RegisterAddressDto,
} from '../../models/auth.model';

@Component({
  selector: 'app-customer-register-send-otp',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CaptchaBlockComponent],
  templateUrl: './customer-register-send-otp.component.html',
})
export class CustomerRegisterSendOtpComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private captcha = inject(CaptchaService);
  private toast = inject(ToastService);
  private router = inject(Router);

  form: FormGroup;
  captchaImage: string | null = null;
  captchaLoading = false;
  captchaValue = '';
  submitLoading = false;

  // At least 8 chars, 1 uppercase, 1 digit, 1 special character
  private passwordStrengthRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[^\w\s]).{8,}$/;

  constructor() {
    this.form = this.fb.group(
      {
        firstName: ['', Validators.required],
        middleName: [''],
        lastName: ['', Validators.required],
        email: ['', [Validators.required, Validators.email]],
        phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
        password: [
          '',
          [
            Validators.required,
            Validators.minLength(8),
            Validators.pattern(this.passwordStrengthRegex),
          ],
        ],
        confirmPassword: ['', Validators.required],
        dateOfBirth: ['', Validators.required],
        pan: ['', [Validators.required, Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]$/)]],
        aadhar: ['', [Validators.required, Validators.pattern(/^[0-9]{12}$/)]],
        addressLine1: ['', Validators.required],
        addressLine2: [''],
        pincode: ['', [Validators.required, Validators.pattern(/^[0-9]{6}$/)]],
        city: ['', Validators.required],
        state: ['', Validators.required],
      },
      { validators: this.passwordsMatchValidator }
    );
  }

  ngOnInit(): void {
    this.loadCaptcha();
  }

  // Form-group level validator: password must equal confirmPassword
  private passwordsMatchValidator(group: AbstractControl): ValidationErrors | null {
    const password = group.get('password')?.value ?? '';
    const confirmPassword = group.get('confirmPassword')?.value ?? '';
    if (!password && !confirmPassword) return null;
    return password === confirmPassword ? null : { passwordsMismatch: true };
  }

  // Convenience getters
  get passwordCtrl() {
    return this.form.get('password');
  }
  get confirmPasswordCtrl() {
    return this.form.get('confirmPassword');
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
    const v = this.form.value;
    const body: RegisterSendOtpRequest = {
      captchaValue: this.captchaValue.trim(),
      user: {
        firstName: v.firstName,
        middleName: v.middleName || undefined,
        lastName: v.lastName,
        email: v.email,
        phone: v.phone,
        password: v.password,
      } as RegisterUserDto,
      customerProfile: {
        dateOfBirth: v.dateOfBirth,
        pan: v.pan,
        aadhar: v.aadhar,
        address: {
          addressLine1: v.addressLine1,
          addressLine2: v.addressLine2 || undefined,
          pincode: v.pincode,
          city: v.city,
          state: v.state,
        } as RegisterAddressDto,
      } as RegisterCustomerProfileDto,
    };
    this.submitLoading = true;
    this.auth.registerSendOtp(body).subscribe({
      next: () => {
        this.submitLoading = false;
        this.toast.show('success', 'OTP sent to your email and phone');
        this.router.navigate(['/cust/register/verify'], {
          state: {
            registerSendOtp: body,
            user: body.user,
            customerProfile: body.customerProfile,
          },
        });
      },
      error: () => {
        this.submitLoading = false;
        this.loadCaptcha();
      },
    });
  }
}