import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {Article} from "../../../services/article.service";
import {environment} from "../../../../environments/environment";
import {WishlistService} from "../../../services/wishlist.service";
import {AuthService} from "../../../services/auth.service";
import {RouterLink} from "@angular/router";
import {AdminArticleService} from "../../../services/admin-article.service";

@Component({
  selector: 'app-admin-article-list',
  standalone: true,
  imports: [
    FormsModule,
    NgForOf,
    NgIf,
    NgClass,
    RouterLink
  ],
  templateUrl: './admin-article-list.component.html',
  styleUrl: './admin-article-list.component.scss'
})
export class AdminArticleListComponent implements OnInit {
  articles: Article[] = [];
  wishlistArticleIds: Set<number> = new Set();
  backendUrl = environment.backendUrl;
  currentUserId: string;

  searchTerm: string = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  selectedCategories: string[] = [];

  allCategories: string[] = ['AlgebraBooks', 'LectureScriptCopies'];


  constructor(
    private adminArticleService: AdminArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService) {}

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

  ngOnInit(): void {
    this.currentUserId = this.authService.getCurrentUserId()

    this.adminArticleService.getAllArticles().subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
    });
    this.wishlistService.getArticlesInWishlist().subscribe({
      next: articles => {
        this.wishlistArticleIds = new Set(articles.map(a => a.id));

      },
      error: err => console.error('Failed to load wishlist', err)
    });
  }

  onFilterSubmit(searchTerm: string, minPrice: number, maxPrice:number, categories: string[]) {
    this.adminArticleService.search(searchTerm,minPrice,maxPrice,categories).subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
    });
    this.wishlistService.getArticlesInWishlist().subscribe({
      next: articles => {
        this.wishlistArticleIds = new Set(articles.map(a => a.id));
      },
      error: err => console.error('Failed to load wishlist', err)
    });
  }

  onCategoryChange(category: string, event: Event) {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) {
      this.selectedCategories.push(category);
    } else {
      this.selectedCategories = this.selectedCategories.filter(c => c !== category);
    }
  }
}
