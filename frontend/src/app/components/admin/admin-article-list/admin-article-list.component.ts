import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {Article} from "../../../services/article.service";
import {environment} from "../../../../environments/environment";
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
  backendUrl = environment.backendUrl;
  currentUserId: string;

  searchTerm: string = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  selectedCategories: string[] = [];

  allCategories: string[] = ['AlgebraBooks', 'LectureScriptCopies'];


  constructor(
    private adminArticleService: AdminArticleService,
    private authService: AuthService) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getCurrentUserId()

    this.adminArticleService.getAllArticles().subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
    });
  }

  onFilterSubmit(searchTerm: string, minPrice: number, maxPrice:number, categories: string[]) {
    this.adminArticleService.search(searchTerm,minPrice,maxPrice,categories).subscribe({
      next: data => this.articles = data,
      error: err => console.error('Failed to load articles', err)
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
