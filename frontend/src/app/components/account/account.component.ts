import { Component, OnInit } from '@angular/core';
import { UserService, User } from 'src/app/services/user.service';
import {FormControl, FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import {ToastrService} from "ngx-toastr";
import {Article, ArticleService} from "../../services/article.service";
import {WishlistService} from "../../services/wishlist.service";
import {environment} from "../../../environments/environment";
import {ActivatedRoute, RouterLink} from "@angular/router";
import {AuthService} from "../../services/auth.service";

import { startWith } from 'rxjs';
import { MatAutocompleteSelectedEvent } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import {HttpClient, HttpClientModule} from "@angular/common/http"
import { MatDialog } from '@angular/material/dialog';
import {ConfirmDeleteDialogComponent} from "./account-delete/account-confirm-delete-dialog.component";







@Component({
  selector: 'app-account',
  templateUrl: './account.component.html',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf,
    NgForOf,
    NgClass,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    HttpClientModule
  ],
  standalone: true,
  styleUrls: ['./account.component.scss']
})
export class AccountComponent implements OnInit {
  user!: User;
  isLoading = true;
  accountForm!: UntypedFormGroup;
  submitted = false;
  articles: Article[] = [];
  wishlistArticleIds: Set<number> = new Set();
  backendUrl = environment.backendUrl;
  viewedUserId: string | null = null;
  isOwnProfile: boolean = true;
  error = false;
  errorMessage = '';
  previewUrl?: string;
  selectedImageFile?: File;
  private imageWasPreviouslySet: boolean;
  private imageHasChanged: boolean = false;
  originalAccountValues: any;
  allZipEntries: { PLZ: string, Ort: string }[] = [];
  filteredZipcodes: { PLZ: string, Ort: string }[] = [];
  filteredCities: { PLZ: string, Ort: string }[] = [];



  constructor(private userService: UserService,
              private formBuilder: UntypedFormBuilder,
              private articleService: ArticleService,
              private wishlistService: WishlistService,
              private route: ActivatedRoute,
              private authService: AuthService,
              private toastr: ToastrService,
              private http: HttpClient,
              private dialog: MatDialog,
  ) {}

  ngOnInit(): void {
    this.viewedUserId = this.route.snapshot.paramMap.get('id');
  if (this.viewedUserId){
    this.isOwnProfile = false;
  }





    // get profile data
    this.userService.getCurrentUser(this.viewedUserId).subscribe({
      next: (data) => {
        this.user = data;

        if (data.imagePath) {
          this.previewUrl =  this.backendUrl + "/api/images/" + data.imagePath;
          this.imageWasPreviouslySet = true;
        }

        this.accountForm = this.formBuilder.group({
          username: [data.username, [
            Validators.required,
            Validators.minLength(2),
            Validators.maxLength(255),
            this.usernameValidator.bind(this)
          ]],
          email: [data.email, [
            Validators.required,
            Validators.email
          ]],
          firstName: [data.firstName, [
            Validators.minLength(2),
            Validators.maxLength(255)
          ]],
          lastName: [data.lastName, [
            Validators.minLength(2),
            Validators.maxLength(255)
          ]],
          zipCode: [data.zipCode, [
            this.zipCodeValidator.bind(this)
          ]],
          city: [data.city, [
            Validators.minLength(2),
            Validators.maxLength(255)
          ]],
          description: [data.description, [
            Validators.maxLength(4095)
          ]]
        });
        this.isLoading = false;

        if ( this.authService.getCurrentUserEmail() == this.user.email){
          this.isOwnProfile = true;

        }
        let userId: string;
        if (this.isOwnProfile){
          userId = this.user.id;
        } else {
          userId = this.viewedUserId;
        }

        // get articles
        this.articleService.getAllArticlesFromUser(userId).subscribe({
          next: data => this.articles = data,
          error: err => console.error('Failed to load articles', err)
        });

        this.http.get<{ PLZ: string, Ort: string }[]>('assets/media/data/plz_austria.json').subscribe({
          next: (data) => {
            this.allZipEntries = data;

            this.accountForm.get('zipCode')!.valueChanges.pipe(startWith('')).subscribe(zip => {
              const search = zip?.toString().toLowerCase();
              this.filteredZipcodes = this.allZipEntries.filter(entry =>
                entry.PLZ.startsWith(search) || entry.Ort.toLowerCase().includes(search)
              );
            });

            this.accountForm.get('city')!.valueChanges.pipe(startWith('')).subscribe(city => {
              const search = city?.toString().toLowerCase();
              this.filteredCities = this.allZipEntries.filter(entry =>
                entry.Ort.toLowerCase().includes(search)
              );
            });
          },
          error: (err) => {
            console.error(' Failed to load plz_austria.json:', err);
          }
        });





        // this.wishlistService.getArticlesInWishlist().subscribe({
        //   next: articles => {
        //     this.wishlistArticleIds = new Set(articles.map(a => a.id));
        //   },
        //   error: err => console.error('Failed to load wishlist', err)
        // });
      },
      error: (err) => {
        console.error('Failed to load user:', err);
        this.isLoading = false;
      }
    });






  }

  onZipSelected(event: MatAutocompleteSelectedEvent) {
    const selectedZip = event.option.value;
    const entry = this.allZipEntries.find(e => e.PLZ === selectedZip);
    if (entry) {
      this.accountForm.patchValue({ city: entry.Ort });
    }
  }

  onCitySelected(event: MatAutocompleteSelectedEvent) {
    const selectedCity = event.option.value;
    const entry = this.allZipEntries.find(e => e.Ort === selectedCity);
    if (entry) {
      this.accountForm.patchValue({ zipCode: entry.PLZ });
    }
  }

  get zipControl(): FormControl {
    return this.accountForm.get('zipCode') as FormControl;
  }

  get cityControl(): FormControl {
    return this.accountForm.get('city') as FormControl;
  }



  editMode = false;


  toggleEditMode() {

    if (!this.editMode) {

      this.originalAccountValues = this.accountForm.getRawValue();
    } else {

      this.accountForm.reset(this.originalAccountValues);

    }

    this.editMode = !this.editMode;

     if ((this.previewUrl == null || this.imageHasChanged) && this.user.imagePath ){
       this.previewUrl = this.backendUrl + "/api/images/" + this.user.imagePath;
       this.imageHasChanged = false;

     }


  }





  onImageSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      if (this.selectedImageFile || this.imageWasPreviouslySet) {

        this.imageHasChanged = true;

      }
      this.selectedImageFile = file;

      const reader = new FileReader();
      reader.onload = () => {
        this.previewUrl = reader.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  saveChanges() {
    if (!this.user) return;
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

    const formData = new FormData();
    formData.append('user', new Blob([JSON.stringify(updateDto)], { type: 'application/json' }));

    if (this.previewUrl && this.selectedImageFile) {
      formData.append('image', this.selectedImageFile);
    }

    if (!this.previewUrl && this.imageWasPreviouslySet) {

      formData.append(
        'deleteImage',
        new Blob([JSON.stringify(true)], { type: 'application/json' })
      );
      this.imageWasPreviouslySet = false;
    }

    this.userService.updateCurrentUser(formData).subscribe({
      next: (updatedUser) => {
        this.user = updatedUser;
        if (updatedUser.imagePath) {
          this.previewUrl = this.backendUrl + "/api/images/" + updatedUser.imagePath;
          this.imageWasPreviouslySet = true;
        }
        this.editMode = false;
        this.toastr.success('Profile updated successfully!');
      },
      error: (err) => {
        console.error('Error updating data:', err);

        const errors: string[] = err?.error?.errors || err?.error?.message?.split('\n') || ['Unexpected error'];
        errors.forEach(e => this.toastr.error(e));
        this.error = true;


        if (err.error && typeof err.error === 'string') {
          this.errorMessage = err.error;
        } else {
          this.errorMessage = 'An unexpected error occurred while saving changes.';
        }

        this.toastr.error(this.errorMessage, 'Update failed');
      }
    });

  }

  vanishError() {
    this.error = false;
  }


  toggleWishlist(article: Article) {
    const isInWishlist = this.wishlistArticleIds.has(article.id);

    if (isInWishlist) {
      this.wishlistService.removeArticleFromWishlistById(article.id).subscribe({
        next: () => this.wishlistArticleIds.delete(article.id),
        error: err => console.error('Failed to remove from wishlist', err)
      });
    } else {
      this.wishlistService.addArticleToWishlistById(article.id).subscribe({
        next: () => this.wishlistArticleIds.add(article.id),
        error: err => console.error('Failed to add to wishlist', err)
      });
    }
  }

  inWishlist(article: Article): boolean {
    return this.wishlistArticleIds.has(article.id);
  }

  usernameValidator(control: any) {
    const value = control.value;
    if (!value) return null;

    const valid = /^[a-zA-ZäöüÄÖÜß0-9\-\\s]+$/.test(value);
    return valid ? null : { invalidUsername: true };
  }

  zipCodeValidator(control: any) {
    const value = control.value;
    if (!value) return null;

    const valid = /^\d{4}$/.test(value);
    return valid ? null : { invalidZipCode: true };
  }

  removeImage(): void {
    this.previewUrl = null;
    this.accountForm.patchValue({ profileImage: null });

  }

  deleteAccount(): void {
    const dialogRef = this.dialog.open(ConfirmDeleteDialogComponent, {
      width: '400px'
    });

    dialogRef.afterClosed().subscribe(password => {
      if (!password) return;

      this.userService.deleteCurrentUser(password).subscribe({
        next: () => {
          this.toastr.success("Your account has been successfully deleted.");
          this.authService.logoutUser();
        },
        error: err => {
          console.error("Error deleting account:", err);

          if (err.status === 401 && err.error === 'Invalid password.') {
            this.toastr.error("Authentication failed. Please check your password.");
          } else {
            this.toastr.error("Failed to delete your account. Please check your password.");
          }
        }

      });
    });
  }


}
