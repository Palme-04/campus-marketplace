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

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(this.baseUrl);
  }

  createStripeAccountRegistrationLink(selectedCountryCode: string): Observable<StripeLinkResponse> {
    return this.http.post<StripeLinkResponse>(`${this.baseUrl}/createStripeAccount`, { countryCode: selectedCountryCode });
  }
}
