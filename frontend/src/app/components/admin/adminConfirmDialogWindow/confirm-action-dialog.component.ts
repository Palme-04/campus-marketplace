import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import {FormsModule} from "@angular/forms";
import {NgForOf, NgIf} from "@angular/common";

@Component({
  selector: 'app-confirm-action-dialog',
  templateUrl: './confirm-action-dialog.component.html',
  standalone: true,
  imports: [
    FormsModule,
    NgIf,
    NgForOf
  ],
})
export class ConfirmActionDialogComponent {
  confirmChecked = false;
  selectedOption: string | undefined;

  constructor(
    public dialogRef: MatDialogRef<ConfirmActionDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: {
      title: string,
      message: string,
      requireCheckbox?: boolean,
      options?: { label: string, value: string }[],
      selectedOption?: string
    }) {}

  confirm(): void {
    if (this.data.requireCheckbox && !this.confirmChecked) {
      return;
    }
    if (this.data.options) {
      this.dialogRef.close(this.selectedOption);
    } else {
      this.dialogRef.close(true);
    }
  }

  cancel(): void {
    this.dialogRef.close(false);
  }
}
