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
  sortByAndOrder: string = "created_at_desc";
  doNotShowSold: boolean = false;

  allCategories: string[] = ['AlgebraBooks', 'LectureScriptCopies'];

  //pagination
  page: number = 0;
  pageSize: number = 5;
  totalNumberOfArticles: number;
  totalNumberOfPages: number;




  constructor(
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService) {}

  reloadArticlesForSorting(sortByAndOrder:string){
    this.sortByAndOrder = sortByAndOrder;
    this.page = 0;
    switch(sortByAndOrder){
      case 'created_at_desc':
        this.sortBy = "created_at";
        this.sortOrder = "desc";
        break;
      case 'created_at_asc':
        this.sortBy = "created_at";
        this.sortOrder = "asc";
        break;
      case 'price_desc':
        this.sortBy = "price";
        this.sortOrder = "desc";
        break;
      case 'price_asc':
        this.sortBy = "price";
        this.sortOrder = "asc";
        break;
    }
    this.reloadArticles();
  }

  reloadArticlesForPageSize(pageSize:number){
    this.pageSize = pageSize;
    this.page = 0;
    this.reloadArticles();
    this.reloadArticles();
  }

  paginationArray: number[];
  numberToShow: number = 3; //CHANGE THIS IF PAGINATION LINK NUMBERS SHOULD BE MORE
  constructPaginationNumbers() {
    this.totalNumberOfPages = Math.ceil(this.totalNumberOfArticles / this.pageSize);
    console.log(this.totalNumberOfPages)
    const totalPages = Math.ceil(this.totalNumberOfArticles / this.pageSize);
    const currentPage = this.page; // assuming this.page is 0-indexed

    let start = Math.max(currentPage - Math.floor(this.numberToShow / 2), 0);
    let end = start + this.numberToShow;

    if (end > totalPages) {
      end = totalPages;
      start = Math.max(end - this.numberToShow, 0);
    }

    this.paginationArray = Array.from({ length: end - start }, (_, i) => i + start + 1);
  }

  reloadArticlesForPage(page:number){
    if(this.page != page){
      this.page = page;
      this.reloadArticles();
    }
  }

  reloadArticles(){
    this.onFilterSubmit(this.searchTerm, this.minPrice, this.maxPrice, this.selectedCategories, this.doNotShowSold)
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

  ngOnInit(): void {
    this.currentUserId = this.authService.getCurrentUserId()

    this.articleService.search(
      this.searchTerm,
      this.minPrice,
      this.maxPrice,
      this.selectedCategories,
      this.page,
      this.pageSize,
      this.sortBy,
      this.sortOrder,
      this.doNotShowSold,
      -1234234,
      false
    ).subscribe({
      next: data => {
        this.articles = data.articles;
        this.totalNumberOfArticles = data.totalCount;
        this.constructPaginationNumbers()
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
      false
    ).subscribe({
      next: data => {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.selectedCategories = categories;
        this.doNotShowSold = doNotShowSold;
        this.articles = data.articles;
        this.totalNumberOfArticles = data.totalCount;
        this.constructPaginationNumbers()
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
