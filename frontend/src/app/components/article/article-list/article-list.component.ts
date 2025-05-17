import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ArticleService, Article } from '../../../services/article.service';
import { HttpClientModule } from '@angular/common/http';
import {WishlistService} from "../../../services/wishlist.service";
import { environment } from '../../../../environments/environment';
import {RouterLink} from "@angular/router";
import {AuthService} from "../../../services/auth.service";


@Component({
  selector: 'app-article-list',
  standalone: true,
  imports: [CommonModule, HttpClientModule, RouterLink],
  templateUrl: './article-list.component.html',
  styleUrls: ['./article-list.component.scss']
})
export class ArticleListComponent implements OnInit {
  articles: Article[] = [];
  wishlistArticleIds: Set<number> = new Set();
  backendUrl = environment.backendUrl;
  currentUserId: string;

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
}
