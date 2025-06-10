import {Component, OnInit} from '@angular/core';
import {ArticleDetailDto, ArticleService} from "../../../services/article.service";
import {environment} from "../../../../environments/environment";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {WishlistService} from "../../../services/wishlist.service";
import {AuthService} from "../../../services/auth.service";
import {CurrencyPipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {AdminArticleService} from "../../../services/admin-article.service";
import {ConfirmActionDialogComponent} from "../adminConfirmDialogWindow/confirm-action-dialog.component";
import {MatDialog} from "@angular/material/dialog";
import {ToastrService} from "ngx-toastr";

@Component({
  selector: 'app-admin-article-detail',
  imports: [
    RouterLink,
    NgClass,
    NgIf,
    CurrencyPipe,
    NgForOf
  ],
  templateUrl: './admin-article-detail.component.html',
  styleUrl: './admin-article-detail.component.scss'
})
export class AdminArticleDetailComponent implements OnInit {
  article: ArticleDetailDto | null = null;
  isInWishlist: boolean = false;
  backendUrl = environment.backendUrl;
  currentUserId: number | null = null;
  canEdit: boolean = false;
  isOwnArticle: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService,
    private adminArticleService: AdminArticleService,
    private router: Router,
    private dialog: MatDialog,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getUserId();

    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.articleService.getArticleById(id).subscribe(dto => {
      this.article = dto;

      this.canEdit = (this.currentUserId === dto.seller.id);


      if ( this.authService.getCurrentUserEmail() == this.article.seller.email){
        this.isOwnArticle = true;

      }

      this.wishlistService.getArticlesInWishlist().subscribe(wishlist => {
        this.isInWishlist = wishlist.some(a => a.id === dto.id);
      });
    });

  }

  toggleWishlist(): void {
    if (!this.article) return;

    const articleId = this.article.id;

    if (this.isInWishlist) {
      this.wishlistService.removeArticleFromWishlistById(articleId).subscribe(() => {
        this.isInWishlist = false;
      });
    } else {
      this.wishlistService.addArticleToWishlistById(articleId).subscribe(() => {
        this.isInWishlist = true;
      });
    }
  }

  selectedImageIndex = 0;

  prevImage(): void {
    if (this.article) {
      this.selectedImageIndex =
        (this.selectedImageIndex - 1 + this.article.imageFilenames.length) % this.article.imageFilenames.length;
    }
  }

  nextImage(): void {
    if (this.article) {
      this.selectedImageIndex =
        (this.selectedImageIndex + 1) % this.article.imageFilenames.length;
    }
  }

  deleteArticle(): void {
    if (!this.article) return;

    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Confirm Article Deletion',
        message: `Are you sure you want to delete the article "${this.article.title}"? This action cannot be undone.`,
        requireCheckbox: true
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.adminArticleService.deleteArticleById(this.article.id)
          .subscribe({
            next: () => {
              this.toastr.success('Article deleted successfully.');
              this.router.navigate(['/admin/users', this.article.seller.id]);
            },
            error: err => {
              console.error(`Failed to delete article: `, err);
              this.toastr.error('Error deleting article.');
            }
          });
      }
    });
  }
}
