import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatDialogRef } from '@angular/material/dialog';

@Component({
  selector: 'app-confirm-delete-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './account-confirm-delete-dialog.component.html'

})
export class ConfirmDeleteDialogComponent {
  password: string = '';
  error: string | null = null;
  submitted: boolean = false;

  constructor(public dialogRef: MatDialogRef<ConfirmDeleteDialogComponent>) {}

  confirmDelete(): void {
    this.submitted = true;

    if (!this.password.trim()) {
      this.error = 'Password is required.';
      return;
    }

    if (this.password.length < 8) {
      this.error = 'Password must be at least 8 characters long.';
      return;
    }

    this.error = null; // Reset error on success
    this.dialogRef.close(this.password);
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
