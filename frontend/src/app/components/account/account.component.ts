import {Component, OnInit, ViewChild} from '@angular/core';
import { UserService, User } from 'src/app/services/user.service';
import {FormControl, FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import {ToastrService} from "ngx-toastr";
import {Article, ArticleService} from "../../services/article.service";
import {WishlistService} from "../../services/wishlist.service";
import {environment} from "../../../environments/environment";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {AuthService} from "../../services/auth.service";
import {BlocklistService} from "../../services/blocklist.service";
import {parseInt} from "lodash";
import {UserDetail} from "../../dtos/user-detail";
import {ReportCreateDto, ReportService, ReportUpdateDto} from "../../services/report.service";

import { startWith } from 'rxjs';
import { MatAutocompleteSelectedEvent } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import {HttpClient, HttpClientModule} from "@angular/common/http"
import { MatDialog } from '@angular/material/dialog';
import {ConfirmDeleteDialogComponent} from "./account-delete/account-confirm-delete-dialog.component";
import {ChangePasswordDialogComponent} from "./change-password/change-password-dialog.component";
import {QuillEditorComponent} from "ngx-quill";
import {ConfirmActionDialogComponent} from "../ConfirmDialogWindow/confirm-action-dialog.component";
import {CdkTrapFocus} from "@angular/cdk/a11y";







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
    HttpClientModule,
    QuillEditorComponent,
    CdkTrapFocus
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
  userIsBlocked: boolean;
  blockedUsers: UserDetail[];
  modalOpen = false;
  reportedUserId!: number;
  reportViolations = ['Inappropriate Content', 'Fraudulent Activity', 'Harassment / Spam', 'Prohibited Items'];
  selectedViolations: boolean[] = new Array(4).fill(false);
  reportMessage: string = '';
  allZipEntries: { PLZ: string, Ort: string }[] = [];
  filteredZipcodes: { PLZ: string, Ort: string }[] = [];
  filteredCities: { PLZ: string, Ort: string }[] = [];
  isLoggedIn: boolean = true;



  constructor(private userService: UserService,
              private formBuilder: UntypedFormBuilder,
              private articleService: ArticleService,
              private wishlistService: WishlistService,
              private route: ActivatedRoute,
              private authService: AuthService,
              private toastr: ToastrService,
              private blocklistService: BlocklistService,
              private reportService: ReportService,
              private http: HttpClient,
              private dialog: MatDialog,
              private router: Router
  ) {}

  ngOnInit(): void {
    this.viewedUserId = this.route.snapshot.paramMap.get('id');
    if (this.viewedUserId){
      this.isOwnProfile = false;
    }

    if (!this.authService.isLoggedIn()){
      this.isLoggedIn = false;
      this.isOwnProfile = false;
    }


    // if isOwnProfile show blocked users
    if (this.isOwnProfile){
      this.blocklistService.getBlocklistOfUser().subscribe({
        next: (blockedUsers) => {
          this.blockedUsers = blockedUsers;
        },
        error: err => {
          console.error("Error fetching blocked users:", err);
          this.toastr.error("Failed to fetch blocked user.");
        }
      })
    }


    // check if user is blocked
    if(!this.isOwnProfile && this.isLoggedIn){
      this.blocklistService.isUserBlocked(parseInt(this.viewedUserId)).subscribe(isBlocked => {
        if(isBlocked){
          this.userIsBlocked = true;
        } else {
          this.userIsBlocked = false;
        }
      })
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
        if (this.isOwnProfile && this.isLoggedIn) {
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
        }

      },
      error: (err) => {
        console.error('Failed to load user:', err);
        this.isLoading = false;
        if (err.status === 403 || err.status === 404) {
          this.toastr.warning("This profile is not available.");
          this.router.navigate(['/articles']);
        } else {
          this.toastr.error("Unexpected error loading user.");
        }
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

        //
        // if (err.error && typeof err.error === 'string') {
        //   this.errorMessage = err.error;
        // } else {
        //   this.errorMessage = 'An unexpected error occurred while saving changes.';
        // }
        //
        // this.toastr.error(this.errorMessage, 'Update failed');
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
          } else if (err.status === 400) {
            const errorMessage = err.error?.errors?.[0] ?? 'Error deleting account';
            this.toastr.error(errorMessage, 'Error');
          } else {
            this.toastr.error("Failed to delete your account. Please check your password.");
          }
        }

      });
    });
  }




  blockUser(blockId: number): void {
    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Block User',
        message: 'Are you sure you want to block this user?',
        requireCheckbox: false
      }
    });

    dialogRef.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;

      this.blocklistService.createBlockListEntry(blockId).subscribe({
        next: () => {
          this.userIsBlocked = true;
          this.toastr.success("User successfully blocked!");
        },
        error: err => {
          console.error("Error blocking user:", err);
          this.toastr.error("Failed to block user.");
        }
      });
    });
  }

  unblockUser(blockId: number): void {
    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Unblock User',
        message: 'Are you sure you want to unblock this user?',
        requireCheckbox: false
      }
    });

    dialogRef.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;

      this.blocklistService.deleteBlockListEntry(blockId).subscribe({
        next: () => {
          this.userIsBlocked = false;
          this.blockedUsers = this.blockedUsers.filter(user => user.id !== blockId);
          this.toastr.success("User successfully unblocked!");
        },
        error: err => {
          console.error("Error unblocking user:", err);
          this.toastr.error("Failed to unblock user.");
        }
      });
    });
  }

  openReportModal(userId: number): void {
    this.reportedUserId = userId;
    this.modalOpen = true;
    this.selectedViolations = [false, false, false, false];
    this.reportMessage = '';
  }

  closeReportModal(): void {
    this.modalOpen = false;
  }

  onViolationToggle(index: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    this.selectedViolations[index] = checkbox.checked;
  }

  submitReport(): void {
    const report = {
      userId: this.reportedUserId,
      reasons: this.selectedViolations,
      message: this.reportMessage
    };

    const dto: ReportCreateDto = {
      reportedId:    this.reportedUserId,
      reportMessage: this.reportMessage,
      violationInappropriateContent:   this.selectedViolations[0],
      violationFraudulentActivity:   this.selectedViolations[1],
      violationHarassmentSpam:   this.selectedViolations[2],
      violationProhibitedItems:   this.selectedViolations[3],
    };

    this.reportService.createReport(dto).subscribe({
      next: () => {
        this.toastr.success("User successfully reported!");
      },
      error: err => {
        console.error("Error reporting user:", err);
        this.toastr.error("Failed to report user.");
      }
    });

    this.closeReportModal();
  }

  openChangePasswordDialog(): void {
    const dialogRef = this.dialog.open(ChangePasswordDialogComponent, {
      width: '400px'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;

      const { oldPassword, newPassword } = result;

      this.userService.changePassword(oldPassword, newPassword).subscribe({
        next: () =>  this.toastr.success('Password changed successfully.'),
        error: () =>  this.toastr.error('Password change failed: current password invalid!')
      });
    });
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };

  protected readonly parseInt = parseInt;

  // ---------- Quill handling ----------
  readonly maxChars = 500;

  @ViewChild('editorRef') editor!: QuillEditorComponent;
  private editorReady = false;

  ngAfterViewChecked(): void {
    if (!this.editorReady && this.editor?.quillEditor) {
      const quill = this.editor.quillEditor;

      quill.on('text-change', () => {
        const plain = quill.getText().replace(/\n/g,'').trimEnd();
        if (plain.length > this.maxChars) {
          quill.setText(plain.substring(0, this.maxChars));
          quill.setSelection(this.maxChars, 0);
        }
      });

      quill.root.addEventListener('keydown', (e: KeyboardEvent) => {
        const len      = this.getPlainTextLength();
        const selLen   = window.getSelection()?.toString().length ?? 0;

        if (len - selLen >= this.maxChars &&
          e.key.length === 1 && !e.ctrlKey && !e.metaKey) {
          e.preventDefault();
        }
      });

      this.editorReady = true;
    }
  }

  getPlainTextLength(): number {
    const quill = this.editor?.quillEditor;
    return quill ? quill.getText().trimEnd().length : 0;
  }

  enforceMaxLength(e: KeyboardEvent) {
  }

}
