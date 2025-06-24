import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {Article} from "../../../services/article.service";
import {environment} from "../../../../environments/environment";
import {AuthService} from "../../../services/auth.service";
import {RouterLink} from "@angular/router";
import {CategoryLabelPipe} from "../../../utils/category-labels";
import {ArticleCategory} from "../../../dtos/article-category";
import {AdminArticleService} from "../../../services/admin-article.service";

@Component({
  selector: 'app-admin-article-list',
  standalone: true,
  imports: [
    FormsModule,
    NgForOf,
    NgIf,
    NgClass,
    RouterLink,
    CategoryLabelPipe
  ],
  templateUrl: './admin-article-list.component.html',
  styleUrl: './admin-article-list.component.scss'
})
export class AdminArticleListComponent implements OnInit {
  articles: Article[] = [];
  backendUrl = environment.backendUrl;
  currentUserId: string;
  isLoggedIn: boolean;

  isSearchOpen = false;

  // Suchfilter
  searchTerm: string = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  selectedCategories: string[] = [];
  sortBy: string = "created_at";
  sortOrder: string = "desc";
  sortByAndOrder: string = "created_at_desc";
  doNotShowSold: boolean = false;

  allCategories = Object.values(ArticleCategory);

  // Pagination
  page: number = 0;
  pageSize: number = 5;
  totalNumberOfArticles: number;
  totalNumberOfPages: number;
  paginationArray: number[];
  numberToShow: number = 3;

  constructor(
    private articleService: AdminArticleService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getCurrentUserId();
    this.isLoggedIn = !!this.currentUserId;
    this.reloadArticles();
  }

  reloadArticles(): void {
    this.onFilterSubmit(this.searchTerm, this.minPrice, this.maxPrice, this.selectedCategories, this.doNotShowSold);
  }

  onFilterSubmit(searchTerm: string, minPrice: number, maxPrice: number, categories: string[], doNotShowSold: boolean): void {
    this.articleService.search(
      searchTerm,
      minPrice,
      maxPrice,
      categories,
      this.page,
      this.pageSize,
      this.sortBy,
      this.sortOrder,
      doNotShowSold,
      -1234234, // eventuell mit richtiger userId ersetzen
      false
    ).subscribe({
      next: data => {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.selectedCategories = categories;
        this.doNotShowSold = doNotShowSold;
        this.articles = data.articles;
        this.totalNumberOfArticles = data.totalCount;
        this.constructPaginationNumbers();
      },
      error: err => console.error('Failed to load articles', err)
    });
  }

  reloadArticlesForSorting(sortByAndOrder: string): void {
    this.sortByAndOrder = sortByAndOrder;
    this.page = 0;

    switch (sortByAndOrder) {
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

  reloadArticlesForPageSize(pageSize: number): void {
    this.pageSize = pageSize;
    this.page = 0;
    this.reloadArticles();
  }

  reloadArticlesForPage(page: number): void {
    if (this.page !== page) {
      this.page = page;
      this.reloadArticles();
    }
  }

  constructPaginationNumbers(): void {
    this.totalNumberOfPages = Math.ceil(this.totalNumberOfArticles / this.pageSize);
    const totalPages = this.totalNumberOfPages;
    const currentPage = this.page;

    let start = Math.max(currentPage - Math.floor(this.numberToShow / 2), 0);
    let end = start + this.numberToShow;

    if (end > totalPages) {
      end = totalPages;
      start = Math.max(end - this.numberToShow, 0);
    }

    this.paginationArray = Array.from({ length: end - start }, (_, i) => i + start + 1);
  }

  onCategoryChange(category: string, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) {
      this.selectedCategories.push(category);
    } else {
      this.selectedCategories = this.selectedCategories.filter(c => c !== category);
    }
  }
}
