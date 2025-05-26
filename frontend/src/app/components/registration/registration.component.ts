import { Component } from '@angular/core';
import {UntypedFormBuilder, UntypedFormGroup, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {AuthService} from '../../services/auth.service';
import {RegistrationRequest} from "../../dtos/registration-request";
import {UserDetail} from "../../dtos/user-detail";
import {ToastrService} from 'ngx-toastr';

@Component({
  selector: 'app-registration',
  templateUrl: './registration.component.html',
  styleUrl: './registration.component.scss',
  standalone: false
})
export class RegistrationComponent {

  registrationForm: UntypedFormGroup;
  submitted = false;

  constructor(
    private formBuilder: UntypedFormBuilder,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {
    this.registrationForm = this.formBuilder.group({
      username: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      passwordConfirm: ['', [Validators.required, Validators.minLength(8)]]
    });
  }

  register() {
    this.submitted = true;

    if (this.registrationForm.valid) {
      if (!this.passwordsMatch(this.registrationForm)) {
        this.toastr.error('The confirmation password does not match the original password.', 'Registration Error');
        return;
      }

      const regRequest: RegistrationRequest = new RegistrationRequest(
        this.registrationForm.controls.username.value,
        this.registrationForm.controls.email.value,
        this.registrationForm.controls.password.value
      );

      this.registerUser(regRequest);

    } else {
      this.toastr.error('Form input is invalid. Please check all required fields.', 'Validation Error');
    }
  }

  registerUser(regRequest: RegistrationRequest) {
    this.authService.registrateUser(regRequest).subscribe({
      next: (user: UserDetail) => {
        this.toastr.success('You have successfully registered.', 'Welcome 🎉');
        this.router.navigate(['/']);
      },
      error: error => {
        console.error('Registration failed:', error);
        if (error.status === 409 && error.error) {
          this.toastr.error(error.error, 'Registration Failed');
        } else {
          this.toastr.error('Could not register. Please try again later.', 'Registration Failed');
        }
      }

    });
  }

  passwordsMatch(form: UntypedFormGroup): boolean {
    return form.controls.password.value === form.controls.passwordConfirm.value;
  }

  ngOnInit() {}
}
