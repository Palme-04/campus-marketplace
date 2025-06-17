import {Component, OnInit} from '@angular/core';
import {ActivatedRoute} from "@angular/router";
import {PaymentService} from "../../../services/payment.service";

@Component({
  selector: 'app-refresh-account-onboarding-link',
  standalone: true,
  imports: [],
  templateUrl: './refresh-account-onboarding-link.component.html',
  styleUrl: './refresh-account-onboarding-link.component.scss'
})
export class RefreshAccountOnboardingLinkComponent implements OnInit{


  constructor(
    private route: ActivatedRoute,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    const returnUrl = `${window.location.origin}#${this.route.snapshot.queryParamMap.get('returnRoute')}`
    const refreshUrl = window.location.href;
    this.paymentService.refreshStripeAccountOnboardingLink(returnUrl, refreshUrl).subscribe({
      next: (response) => {
        window.location.href = response.url;
      },
      error: (err) => {
        console.error("Error refreshing stripe account link: " + err);
          window.location.href = returnUrl;
      }
    });
  }

}
