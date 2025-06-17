import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ArticleService, Article } from '../../../services/article.service';
import { HttpClientModule } from '@angular/common/http';
import {WishlistService} from "../../../services/wishlist.service";
import { environment } from '../../../../environments/environment';
import {RouterLink} from "@angular/router";
import {FormsModule} from "@angular/forms";
import {AuthService} from "../../../services/auth.service";


@Component({
  selector: 'app-article-list',
  standalone: true,
  imports: [CommonModule, HttpClientModule, RouterLink, FormsModule],
  templateUrl: './article-list.component.html',
  styleUrls: ['./article-list.component.scss']
})
export class ArticleListComponent implements OnInit {
  articles: Article[] = [];
  wishlistArticleIds: Set<number> = new Set();
  backendUrl = environment.backendUrl;
  currentUserId: string;

  //search
  searchTerm: string = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  selectedCategories: string[] = [];
  sortBy: string = "created_at";
  sortOrder: string = "desc";
  doNotShowSold: boolean = false;

  allCategories: string[] = ['AlgebraBooks', 'LectureScriptCopies'];

  //pagination
  page: number = 0;
  pageSize: number = 20;
  totalNumberOfArticles: number;




  constructor(
    private articleService: ArticleService,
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

    this.articleService.getAllArticles().subscribe({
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

  onFilterSubmit(searchTerm: string, minPrice: number, maxPrice:number, categories: string[], doNotShowSold: boolean): void {
    this.articleService.search(searchTerm,
      minPrice,
      maxPrice,
      categories,
      this.page,
      this.pageSize,
      this.sortBy,
      this.sortOrder,
      doNotShowSold,
      1,
      false).subscribe({
      next: data => {
        this.articles = data.articles;
        this.totalNumberOfArticles = data.totalCount;
        },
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
