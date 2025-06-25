import { Component, OnInit } from '@angular/core';
import { Article, ArticleService } from '../../services/article.service';
import { WishlistService } from '../../services/wishlist.service';
import { environment } from '../../../environments/environment';
import { ToastrService } from 'ngx-toastr';
import { AuthService } from '../../services/auth.service';
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {RouterLink} from "@angular/router";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'my-products',
  templateUrl: './my-products.component.html',
  styleUrls: ['my-products.component.scss'],
  imports: [
    NgClass,
    RouterLink,
    NgIf,
    NgForOf,
    FormsModule,
    ReactiveFormsModule
  ],

  standalone: true
})
export class MyProductsComponent implements OnInit {
  articles: Article[] = [];
  wishlistArticleIds: Set<number> = new Set();
  backendUrl = environment.backendUrl;
  isLoading = true;
  filterAvailable = true;
  filterSold = true;
  selectedStatus: string = 'ALL';

  constructor(
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    const currentUserId = this.authService.getCurrentUserId();

    this.articleService.getAllArticlesFromUser(currentUserId).subscribe({
      next: articles => {
        this.articles = articles;
        this.isLoading = false;
      },
      error: err => {
        console.error('Failed to load articles', err);
        this.toastr.error('Artikel konnten nicht geladen werden.');
        this.isLoading = false;
      }
    });

    this.wishlistService.getArticlesInWishlist().subscribe({
      next: articles => {
        this.wishlistArticleIds = new Set(articles.map(a => a.id));
      },
      error: err => console.error('Failed to load wishlist', err)
    });
  }

  toggleWishlist(article: Article): void {
    const isInWishlist = this.wishlistArticleIds.has(article.id);

    if (isInWishlist) {
      this.wishlistService.removeArticleFromWishlistById(article.id).subscribe({
        next: () => this.wishlistArticleIds.delete(article.id),
        error: err => {
          console.error('Failed to remove from wishlist', err);
          this.toastr.error('Entfernen aus der Wunschliste fehlgeschlagen.');
        }
      });
    } else {
      this.wishlistService.addArticleToWishlistById(article.id).subscribe({
        next: () => this.wishlistArticleIds.add(article.id),
        error: err => {
          console.error('Failed to add to wishlist', err);
          this.toastr.error('Hinzufügen zur Wunschliste fehlgeschlagen.');
        }
      });
    }
  }

  inWishlist(article: Article): boolean {
    return this.wishlistArticleIds.has(article.id);
  }

  expandedArticleId?: number;

  toggleExpand(articleId: number) {
    this.expandedArticleId = (this.expandedArticleId === articleId) ? undefined : articleId;
  }

  isTruncated(desc: string): boolean {
    const text = desc.replace(/<[^>]*>/g, '');
    return text.length > 250;
  }


  filteredArticles(): Article[] {
    if (this.selectedStatus === 'ALL') {
      return this.articles;
    }
    return this.articles.filter(article => article.status === this.selectedStatus);
  }


}
