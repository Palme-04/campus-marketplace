import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {catchError, map, Observable, of} from "rxjs";
import {User} from "./user.service";
import {StripeLinkResponse} from "../dtos/stripe-link-response";

export interface PaymentRequest {
  productId: number;
  sellerId: number;
  successUrl: string;
  failureUrl: string;
  negotiatedPrice: number;
}

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private baseUrl = environment.backendUrl + '/api/payments';

  constructor(private http: HttpClient) { }


  createStripeAccountOnboardingLink(countryCode: string, returnUrl: string, refreshUrl: string): Observable<StripeLinkResponse> {
    return this.http.post<StripeLinkResponse>(`${this.baseUrl}/createStripeAccount`, { countryCode, returnUrl, refreshUrl });
  }

  refreshStripeAccountOnboardingLink(returnUrl: string, refreshUrl: string) {
    return this.http.post<StripeLinkResponse>(`${this.baseUrl}/refreshAccountOnboarding`, { returnUrl, refreshUrl });
  }

  createStripeCheckoutSession(productId: number, sellerId: number, successUrl: string, failureUrl: string, negotiatedPrice: number)
    : Observable<{ sessionId: string }> {
    return this.http.post<{ sessionId: string }>(`${this.baseUrl}/createStripeCheckoutSession`, {
      productId,
      sellerId,
      successUrl,
      failureUrl,
      negotiatedPrice
    });

  }

  isStripeAccountOnboardingCompleteForCurrentUser(): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/stripeAccountOnboardingComplete`);
  }

  isStripeAccountOnboardingCompleteForUserById(userId: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/stripeAccountOnboardingComplete/${userId}`);
  }


}
