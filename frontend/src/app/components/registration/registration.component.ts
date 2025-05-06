import { Component } from '@angular/core';
import {UntypedFormBuilder, UntypedFormGroup, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {AuthService} from '../../services/auth.service';
import {RegistrationRequest} from "../../dtos/registration-request";
import {UserDetail} from "../../dtos/user-detail";

@Component({
  selector: 'app-registration',
  templateUrl: './registration.component.html',
  styleUrl: './registration.component.scss',
  standalone: false
})
export class RegistrationComponent {

  registrationForm: UntypedFormGroup;
  // After first submission attempt, form validation will start
  submitted = false;
  // Error flag
  error = false;
  errorMessage = '';

  constructor(private formBuilder: UntypedFormBuilder, private authService: AuthService, private router: Router) {
    this.registrationForm = this.formBuilder.group({
      username: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      passwordConfirm: ['', [Validators.required, Validators.minLength(8)]]
    });
  }

  /**
   * Form validation will start after the method is called, additionally a RegistrationRequest will be sent
   */
  registerUser() {
    this.submitted = true;
    this.vanishError();
    if (this.registrationForm.valid) {
      if (!this.passwordsMatch(this.registrationForm)) {
        this.errorMessage = 'The confirmation password does not match the original password.';
        this.error = true;
      } else {
        this.error = false;
        const regRequest: RegistrationRequest = new RegistrationRequest(
          this.registrationForm.controls.username.value,
          this.registrationForm.controls.email.value,
          this.registrationForm.controls.password.value);
        this.registrateUser(regRequest);
      }
    } else {
      console.log('Invalid input');
      this.errorMessage = 'Form input is invalid!';
      this.error = true;
    }
  }

  /**
   * Send registration data to the registrationService. If the registration was successfully, the user will be registered in the system
   *
   * @param RegistrationRequest authentication data from the user login form
   */
  registrateUser(regRequest: RegistrationRequest) {
    console.log('Try to registrate user: ' + regRequest.username + ' with email: ' + regRequest.email);
    this.authService.registrateUser(regRequest).subscribe({
      next: (user: UserDetail) => {
        console.log('Successfully registered user: ' + user);
        this.router.navigate(['/login']);
      },
      error: error => {
        console.log('Could not register due to:');
        console.log(error);
        this.error = true;
        if (typeof error.error === 'object') {
          this.errorMessage = error.error.error;
        } else {
          this.errorMessage = error.error;
        }
      }
    });
  }

  /**
   * Error flag will be deactivated, which clears the error message
   */
  vanishError() {
    this.error = false;
  }

  passwordsMatch(form: UntypedFormGroup):boolean {
    const password = form.controls.password?.value;
    const passwordConfirm = form.controls.passwordConfirm?.value;

    return password === passwordConfirm;
  }

  ngOnInit() {
  }

}

