import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {NgIf} from "@angular/common";
import {PasswordResetService} from "../../services/password-reset.service";

@Component({
  selector: 'app-password-reset-request',
  imports: [
    ReactiveFormsModule,
    NgIf
  ],
  standalone: true,
  templateUrl: './password-reset-request.component.html',
  styleUrl: './password-reset-request.component.scss'
})
export class PasswordResetRequestComponent implements OnInit {
  form: FormGroup;
  sent = false;

  constructor(
    private fb: FormBuilder,
    private resetService: PasswordResetService
  ) {
    this.form = this.fb.group({
      email: ['', [Validators.required, Validators.email]]
    });
  }

  ngOnInit(): void {}

  onSubmit() {
    if (!this.form.valid) return;

    const email = this.form.value.email;
    this.resetService.requestPasswordReset(email).subscribe({
      next: () => {
        this.sent = true;
      },
      error: err => {
        console.error('Error requesting Password Reset:', err);
        this.sent = true;
      }
    });
  }
}
