import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { NgForOf, NgIf } from '@angular/common';
import { ArticleService, ArticleDetailDto } from '../../../services/article.service';
import { ArticleStatus } from '../../../dtos/status';
import { environment } from '../../../../environments/environment';
import {AuthService} from "../../../services/auth.service";
import {QuillEditorComponent} from "ngx-quill";
import {ConfirmActionDialogComponent} from "../../ConfirmDialogWindow/confirm-action-dialog.component";
import {MatDialog} from "@angular/material/dialog";
import {ArticleCategory} from "../../../dtos/article-category";
import {CategoryLabelPipe} from "../../../utils/category-labels";

@Component({
  selector: 'app-article-edit',
  standalone: true,
  imports: [ReactiveFormsModule, NgIf, NgForOf, QuillEditorComponent, CategoryLabelPipe],
  templateUrl: './article-edit.component.html',
  styleUrls: ['./article-edit.component.scss']
})
export class ArticleEditComponent implements OnInit {
  articleForm!: FormGroup;
  articleId!: number;
  existingArticle!: ArticleDetailDto;
  newImages: File[] = [];
  deletedImages: string[] = [];
  backendUrl = environment.backendUrl;
  articleStatuses = Object.values(ArticleStatus);
  currentUserId!: number;
  articleCategories = Object.values(ArticleCategory);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private articleService: ArticleService,
    private authService: AuthService,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getUserId();
    this.articleId = Number(this.route.snapshot.paramMap.get('id'));
    this.articleService.getArticleById(this.articleId).subscribe({
      next: (data) => {

        if (data.seller.id !== this.currentUserId) {
          this.router.navigate(['']);
          return;
        }

        this.existingArticle = data;
        this.articleForm = this.fb.group({
          title: [data.title, Validators.required],
          description: [data.description, Validators.required],
          price: [data.price, [Validators.required, Validators.min(0)]],
          status: [data.status, Validators.required],
          category: [data.category, Validators.required]
        });
      },
      error: err => console.error('Failed to load article', err)
    });
  }

  onFileChange(event: Event) {
    const files = (event.target as HTMLInputElement).files;
    if (files) {
      this.newImages = Array.from(files);
    }
  }

  removeExistingImage(filename: string): void {
    this.deletedImages.push(filename);
    this.existingArticle.imageFilenames =
      this.existingArticle.imageFilenames.filter(f => f !== filename);
  }

  onSubmit(): void {
    if (this.articleForm.invalid) return;

    const dto = {
      id: this.articleId,
      title: this.articleForm.value.title,
      description: this.articleForm.value.description,
      price: this.articleForm.value.price,
      status: this.articleForm.value.status,
      category: this.articleForm.value.category
    };

    this.articleService.updateArticleWithImages(
      this.articleId,
      dto,
      this.newImages,
      this.deletedImages
    ).subscribe({
      next: () => this.router.navigate(['/articles', this.articleId]),
      error: err => console.error('Failed to update article', err)
    });
  }

  deleteArticle(): void {
    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Delete Article',
        message: `Do you really want to permanently delete "${this.existingArticle.title}"?`,
        requireCheckbox: true,
        checkboxLabel: 'Yes, I understand this action cannot be undone.'
      }
    });

    dialogRef.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;

      this.articleService.deleteArticle(this.articleId).subscribe({
        next: () => this.router.navigate(['/articles']),
        error: err => console.error("Failed to delete article", err)
      });
    });
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };
}
