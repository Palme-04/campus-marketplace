import { Component, OnInit } from '@angular/core';
import { UserService, User } from 'src/app/services/user.service';
import {FormsModule} from "@angular/forms";
import {NgIf} from "@angular/common";
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import {ToastrService} from "ngx-toastr";


@Component({
  selector: 'app-account',
  templateUrl: './account.component.html',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf
  ],
  standalone: true,
  styleUrls: ['./account.component.scss']
})
export class AccountComponent implements OnInit {
  user!: User;
  isLoading = true;
  accountForm!: UntypedFormGroup;
  submitted = false;


  constructor(private userService: UserService,  private formBuilder: UntypedFormBuilder, private toastr: ToastrService) {}

  ngOnInit(): void {
    this.userService.getCurrentUser().subscribe({
      next: (data) => {
        this.user = data;

        if (data.imagePath) {
          this.previewUrl = "http://localhost:8080/api/images/" + data.imagePath;
        }

        this.accountForm = this.formBuilder.group({
          username: [data.username, [Validators.required]],
          email: [data.email, [Validators.required, Validators.email]],
          firstName: [data.firstName],
          lastName: [data.lastName],
          zipCode: [data.zipCode],
          city: [data.city],
          description: [data.description]
        });
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Fehler beim Laden des Users:', err);
        this.isLoading = false;
      }
    });
  }

  editMode = false;

  toggleEditMode() {
    this.editMode = !this.editMode;
  }


  previewUrl?: string;
  selectedImageFile?: File;


  onImageSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.selectedImageFile = file;

      const reader = new FileReader();
      reader.onload = () => {
        this.previewUrl = reader.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  saveChanges() {

    this.submitted = true;

    if (this.accountForm.invalid) {
      return;
    }

    const formValue = this.accountForm.value;

    const updateDto = {
      username: formValue.username,
      email: formValue.email,
      imagePath: this.user.imagePath,
      zipCode: formValue.zipCode,
      city: formValue.city,
      firstName: formValue.firstName,
      lastName: formValue.lastName,
      description: formValue.description
    };

    // const updateDto = {
    //   username: this.user.username,
    //   email: this.user.email,
    //   imagePath: this.user.imagePath,
    //   zipCode: this.user.zipCode,
    //   city: this.user.city,
    //   firstName: this.user.firstName,
    //   lastName: this.user.lastName,
    //   description: this.user.description
    // };

    const formData = new FormData();
    formData.append('user', new Blob([JSON.stringify(updateDto)], { type: 'application/json' }));

    if (this.selectedImageFile) {
      formData.append('image', this.selectedImageFile);
    }

    this.userService.updateCurrentUser(formData).subscribe({
      next: (updatedUser) => {
        this.user = updatedUser;
        if (updatedUser.imagePath) {
          this.previewUrl = "http://localhost:8080/api/images/" + updatedUser.imagePath;
        }
        this.editMode = false;
        this.toastr.success('Profile updated successfully!');
      },
      error: (err) => {
        console.error('Error updating data:', err);

        const errors: string[] = err?.error?.errors || err?.error?.message?.split('\n') || ['Unexpected error'];
        errors.forEach(e => this.toastr.error(e));
      }
    });

  }


}
