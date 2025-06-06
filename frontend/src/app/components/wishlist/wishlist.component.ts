import {Component, OnInit} from '@angular/core';
import {NgClass, NgForOf} from "@angular/common";
import { CommonModule } from '@angular/common';
import { ArticleService, Article } from '../../services/article.service';
import { HttpClientModule } from '@angular/common/http';
import {WishlistService} from "../../services/wishlist.service";
import {RouterLink} from "@angular/router";

@Component({
  selector: 'app-wishlist',
  standalone: true,
  imports: [
    NgForOf,
    RouterLink,
    NgClass
  ],
  templateUrl: './wishlist.component.html',
  styleUrl: './wishlist.component.scss'
})
export class WishlistComponent implements OnInit{
  articles: Article[] = [];

  constructor(private wishlistService: WishlistService) {}

  addToWishlist(article: Article) {
    this.wishlistService.addArticleToWishlistById(article.id).subscribe({
      next: () => this.articles.push(article),
      error: err => console.error('Failed to add article to wishlist', err)
    });
  }

  removeFromWishlist(article: Article) {
    this.wishlistService.removeArticleFromWishlistById(article.id).subscribe({
      next: () => this.articles = this.articles.filter(a => a.id !== article.id),
      error: err => console.error('Failed to add article to wishlist', err)
    });
  }


  ngOnInit(): void {
    this.wishlistService.getArticlesInWishlist().subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
    });
  }
}




