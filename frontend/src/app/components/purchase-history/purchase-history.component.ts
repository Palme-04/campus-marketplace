import {Component, OnInit} from '@angular/core';
import {CommonModule, NgForOf, NgIf} from '@angular/common';
import { ArticleService, Article } from '../../services/article.service';
import { HttpClientModule } from '@angular/common/http';
import {WishlistService} from "../../services/wishlist.service";
import { environment } from '../../../environments/environment';
import {RouterLink} from "@angular/router";
import {FormsModule} from "@angular/forms";
import {AuthService} from "../../services/auth.service";
@Component({
  selector: 'app-purchase-history',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    NgForOf,
    NgIf,
    RouterLink
  ],
  templateUrl: './purchase-history.component.html',
  styleUrl: './purchase-history.component.scss'
})
export class PurchaseHistoryComponent implements OnInit{
  articles: Article[] = [];
  backendUrl = environment.backendUrl;

  constructor(
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService) {}

  ngOnInit(): void {
    console.log("init for purchase");
    this.articleService.getAllPurchasedArticlesFromCurrentUser().subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
    });
    console.log("done with init for purchase" + this.articles);
  }
}
