import { Component, OnInit } from '@angular/core';
import { UserService, User } from 'src/app/services/user.service';
import {FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import {Article, ArticleService} from "../../services/article.service";
import {WishlistService} from "../../services/wishlist.service";
import {environment} from "../../../environments/environment";
import {ActivatedRoute, RouterLink} from "@angular/router";
import {AuthService} from "../../services/auth.service";


@Component({
  selector: 'app-account',
  templateUrl: './account.component.html',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf,
    NgForOf,
    NgClass,
    RouterLink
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



  constructor(private userService: UserService,
              private formBuilder: UntypedFormBuilder,
              private articleService: ArticleService,
              private wishlistService: WishlistService,
              private route: ActivatedRoute,
              private authService: AuthService) {}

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

        if ( this.authService.getCurrentUserEmail() == this.user.email){
          this.isOwnProfile = true;

        }
        let userId = "";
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
        this.wishlistService.getArticlesInWishlist().subscribe({
          next: articles => {
            this.wishlistArticleIds = new Set(articles.map(a => a.id));
          },
          error: err => console.error('Failed to load wishlist', err)
        });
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
        console.log('User profile updated:', updatedUser);
      },
      error: (err) => {
        console.error('Error updating data:', err);
      }
    });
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
}
