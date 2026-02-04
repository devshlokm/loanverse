/**
 * Auth DTOs aligned with backend (RegisterSendOtpRequest, etc.)
 */

export interface RegisterUserDto {
  firstName: string;
  middleName?: string;
  lastName: string;
  email: string;
  phone: string;
  password: string;
}

export interface RegisterAddressDto {
  addressLine1: string;
  addressLine2?: string;
  pincode: string;
  city: string;
  state: string;
}

export interface RegisterCustomerProfileDto {
  dateOfBirth: string; // ISO date YYYY-MM-DD
  pan: string;
  aadhar: string;
  address: RegisterAddressDto;
}

export interface RegisterSendOtpRequest {
  captchaValue: string;
  user: RegisterUserDto;
  customerProfile: RegisterCustomerProfileDto;
}

export interface RegisterVerifyOtpRequest {
  captchaValue: string;
  user: RegisterUserDto;
  customerProfile: RegisterCustomerProfileDto;
  emailOtp: string;
  phoneOtp: string;
}

export interface SignInSendOtpRequest {
  captchaValue: string;
  username: string;
  password: string;
}

export interface SignInVerifyOtpRequest {
  captchaValue: string;
  username: string;
  password: string;
  otp: string;
}

export interface ForgotPwdSendOtpRequest {
  captchaValue: string;
  username: string;
}

export interface ForgotPwdVerifyOtpRequest {
  captchaValue: string;
  username: string;
  password: string;
  otp: string;
}
