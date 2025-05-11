import { Component, OnInit } from '@angular/core';
import { UserService, User } from 'src/app/services/user.service';
import {FormsModule} from "@angular/forms";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-account',
  templateUrl: './account.component.html',
  imports: [
    FormsModule,
    NgIf
  ],
  styleUrls: ['./account.component.scss']
})
export class AccountComponent implements OnInit {
  user!: User;
  isLoading = true;

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.userService.getCurrentUser().subscribe({
      next: (data) => {
        this.user = data;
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
    const updateDto = {
      username: this.user.username,
      email: this.user.email,
      imagePath: this.user.imagePath,
      zipCode: this.user.zipCode,
      city: this.user.city,
      firstName: this.user.firstName,
      lastName: this.user.lastName,
      description: this.user.description
    };

    const formData = new FormData();
    formData.append('horse', new Blob([JSON.stringify(updateDto)], { type: 'application/json' }));

    if (this.selectedImageFile) {
      formData.append('image', this.selectedImageFile);
    }

    this.userService.updateCurrentUser(formData).subscribe({
      next: (updatedUser) => {
        this.user = updatedUser;
        this.editMode = false;
        console.log('User profile updated:', updatedUser);
      },
      error: (err) => {
        console.error('Error updating data:', err);
      }
    });
  }


}
