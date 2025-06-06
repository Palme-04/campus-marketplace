import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Globals} from "../global/globals";

export interface PasswordResetRequestPayload {
  email: string;
}

export interface PasswordResetPayload {
  token: string;
  newPassword: string;
}

@Injectable({
  providedIn: 'root'
})
export class PasswordResetService {
  private authBaseUri: string = this.globals.backendUri + '/authentication';

  constructor(
              private http: HttpClient,
              private globals: Globals
              ) {}

  requestPasswordReset(email: string): Observable<void> {
    const url = `${this.authBaseUri}/password-reset-request`;
    const body: PasswordResetRequestPayload = { email };
    return this.http.post<void>(url, body);
  }

  resetPassword(token: string, newPassword: string): Observable<void> {
    const url = `${this.authBaseUri}/password-reset`;
    const body: PasswordResetPayload = { token, newPassword };
    return this.http.post<void>(url, body);
  }
}
