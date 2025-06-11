import { Component } from '@angular/core';
import { ArticleService } from '../../../services/article.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import {ToastrService} from "ngx-toastr";
import {UserService} from "../../../services/user.service";
import {PaymentService} from "../../../services/payment.service";

@Component({
  selector: 'app-stripe-account-setup',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stripe-account-setup.component.html',
  styleUrl: './stripe-account-setup.component.scss'
})
export class StripeAccountSetupComponent {
  countries = [
    {code: 'AX', name: 'Åland Islands'},
    {code: 'AL', name: 'Albania'},
    {code: 'AD', name: 'Andorra'},
    {code: 'AT', name: 'Austria'},
    {code: 'BY', name: 'Belarus'},
    {code: 'BE', name: 'Belgium'},
    {code: 'BA', name: 'Bosnia and Herzegovina'},
    {code: 'BG', name: 'Bulgaria'},
    {code: 'HR', name: 'Croatia'},
    {code: 'CZ', name: 'Czech Republic'},
    {code: 'DK', name: 'Denmark'},
    {code: 'EE', name: 'Estonia'},
    {code: 'FO', name: 'Faroe Islands'},
    {code: 'FI', name: 'Finland'},
    {code: 'FR', name: 'France'},
    {code: 'DE', name: 'Germany'},
    {code: 'GI', name: 'Gibraltar'},
    {code: 'GR', name: 'Greece'},
    {code: 'GG', name: 'Guernsey'},
    {code: 'HU', name: 'Hungary'},
    {code: 'IS', name: 'Iceland'},
    {code: 'IE', name: 'Ireland'},
    {code: 'IM', name: 'Isle of Man'},
    {code: 'IT', name: 'Italy'},
    {code: 'JE', name: 'Jersey'},
    {code: 'XK', name: 'Kosovo'},
    {code: 'LV', name: 'Latvia'},
    {code: 'LI', name: 'Liechtenstein'},
    {code: 'LT', name: 'Lithuania'},
    {code: 'LU', name: 'Luxembourg'},
    {code: 'MK', name: 'Macedonia North'},
    {code: 'MT', name: 'Malta'},
    {code: 'MD', name: 'Moldova'},
    {code: 'MC', name: 'Monaco'},
    {code: 'ME', name: 'Montenegro'},
    {code: 'NL', name: 'Netherlands'},
    {code: 'NO', name: 'Norway'},
    {code: 'PL', name: 'Poland'},
    {code: 'PT', name: 'Portugal'},
    {code: 'RO', name: 'Romania'},
    {code: 'SM', name: 'San Marino'},
    {code: 'RS', name: 'Serbia'},
    {code: 'CS', name: 'Serbia and Montenegro'},
    {code: 'SK', name: 'Slovakia'},
    {code: 'SI', name: 'Slovenia'},
    {code: 'ES', name: 'Spain'},
    {code: 'SJ', name: 'Svalbard and Jan Mayen'},
    {code: 'SE', name: 'Sweden'},
    {code: 'CH', name: 'Switzerland'},
    {code: 'UA', name: 'Ukraine'},
    {code: 'GB', name: 'United Kingdom'},
    {code: 'VA', name: 'Vatican City Holy See'}
  ];

  selectedCountryCode: string = 'AT';
  selectedCountryName: string = 'Austria';

  constructor(
    private paymentService: PaymentService,
    private router: Router,
    private toastr: ToastrService,
    private userService: UserService
  ) {
  }


  selectCountry(country: { code: string, name: string }) {
    this.selectedCountryCode = country.code;
    this.selectedCountryName = country.name;
  }

  submitCountry() {
    if (!this.selectedCountryCode) return;

    const currentUrl = window.location.href;
    console.log("Pathname: " + window.location.hash);
    let route = (window.location.hash).slice(1);
    const refreshUrl = `${window.location.origin}/#/payments/refreshStripeAccountOnboardingLink?returnRoute=${route}`
    this.paymentService.createStripeAccountOnboardingLink(this.selectedCountryCode, currentUrl, refreshUrl).subscribe({
      next: (response) => {
          window.location.href = response.url;
      },
      error: (err) => {
        console.log("Error creating stripe account link: " + err);
      }
    });
  }
}


