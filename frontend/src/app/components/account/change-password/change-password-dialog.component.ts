import { Component } from '@angular/core';
import { MatDialogRef } from '@angular/material/dialog';
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-change-password-dialog',
  imports: [
    FormsModule
  ],
  templateUrl: './change-password-dialog.component.html'
})
export class ChangePasswordDialogComponent {
  oldPassword: string = '';
  newPassword: string = '';
  confirmPassword: string = '';
  submitted: boolean = false;
  error: string | null = null;

  constructor(public dialogRef: MatDialogRef<ChangePasswordDialogComponent>) {}

  confirmChange(): void {
    this.submitted = true;

    if (!this.oldPassword || !this.newPassword || !this.confirmPassword) {
      this.error = 'All fields are required.';
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.error = 'New passwords do not match.';
      return;
    }

    if (this.newPassword.length < 8) {
      this.error = 'New password must be at least 8 characters.';
      return;
    }

    // return old and new password
    this.dialogRef.close({
      oldPassword: this.oldPassword,
      newPassword: this.newPassword
    });
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
