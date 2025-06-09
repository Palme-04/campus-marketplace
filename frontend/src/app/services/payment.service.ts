import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {User} from "./user.service";
import {StripeLinkResponse} from "../dtos/stripe-link-response";


@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private baseUrl = environment.backendUrl + '/api/payments';

  constructor(private http: HttpClient) { }


  createStripeAccountOnboardingLink(countryCode: string, returnUrl: string, refreshUrl: string): Observable<StripeLinkResponse> {
    return this.http.post<StripeLinkResponse>(`${this.baseUrl}/createStripeAccount`, { countryCode, returnUrl, refreshUrl });
  }

  createStripeCheckoutSession(productId: number, sellerId: number): Observable<{sessionId: string}> {
    return this.http.post<{ sessionId: string }>(`${this.baseUrl}/createStripeCheckoutSession`,
      { productId, sellerId }
    )
  }
}
