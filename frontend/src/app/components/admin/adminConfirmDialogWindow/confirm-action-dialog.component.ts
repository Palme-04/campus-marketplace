import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import {FormsModule} from "@angular/forms";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-confirm-action-dialog',
  templateUrl: './confirm-action-dialog.component.html',
  standalone: true,
  imports: [
    FormsModule,
    NgIf
  ],
})
export class ConfirmActionDialogComponent {
  confirmChecked = false;
  constructor(
    public dialogRef: MatDialogRef<ConfirmActionDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { title: string, message: string, requireCheckbox?: boolean }
  ) {}

  confirm(): void {
    if (this.data.requireCheckbox && !this.confirmChecked) {
      return;
    }
    this.dialogRef.close(true);
  }

  cancel(): void {
    this.dialogRef.close(false);
  }
}
