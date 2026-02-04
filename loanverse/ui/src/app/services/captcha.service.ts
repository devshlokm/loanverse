import { Injectable } from '@angular/core';
import { ApiService } from './api.service';
import { Observable } from 'rxjs';

export interface CaptchaResponse {
  captchaId: string;
  imageBase64: string;
}

@Injectable({
  providedIn: 'root',
})
export class CaptchaService {
  constructor(private api: ApiService) {}

  getCaptcha(): Observable<CaptchaResponse> {
    return this.api.get<CaptchaResponse>('/get-captcha');
  }
}
