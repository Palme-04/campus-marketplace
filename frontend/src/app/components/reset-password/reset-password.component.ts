import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {ActivatedRoute, Router} from "@angular/router";
import {NgIf} from "@angular/common";
import {PasswordResetService} from "../../services/password-reset.service";

@Component({
  selector: 'app-reset-password',
  imports: [
    ReactiveFormsModule,
    NgIf
  ],
  standalone: true,
  templateUrl: './reset-password.component.html',
  styleUrl: './reset-password.component.scss'
})
export class ResetPasswordComponent implements OnInit {
  form: FormGroup;
  token: string | null = null;
  success = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private resetService: PasswordResetService,
    private router: Router
  ) {
    this.form = this.fb.group({
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      this.token = params.get('token');
      if (!this.token) {
        this.errorMessage = 'No token found.';
      }
    });
  }

  get passwordMismatch(): boolean {
    return this.form.controls.newPassword.value !== this.form.controls.confirmPassword.value;
  }

  onSubmit() {
    if (!this.form.valid || this.passwordMismatch || !this.token) {
      return;
    }

    const newPassword = this.form.value.newPassword;
    this.resetService.resetPassword(this.token, newPassword).subscribe({
      next: () => {
        this.success = true;
        setTimeout(() => this.router.navigate(['/login']), 200);
      },
      error: err => {
        console.error('Error Resetting Password:', err);
        this.errorMessage = err.error?.message || 'There was an error while resetting the Password.';
      }
    });
  }
}
