
import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ArticleService } from '../../../services/article.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import {ToastrService} from "ngx-toastr";

@Component({
  selector: 'app-article-create',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './article-create.component.html',
  styleUrls: ['./article-create.component.scss']
})
export class ArticleCreateComponent {
  form: FormGroup;
  selectedImages: File[] = [];
  imagePreviews: string[] = [];

  constructor(
      private fb: FormBuilder,
      private articleService: ArticleService,
      private router: Router,
      private toastr: ToastrService
  ) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      price: [null, [Validators.required, Validators.min(0.01)]]
    });
  }

  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    this.selectedImages = Array.from(input.files);
    this.imagePreviews = [];

    for (const file of this.selectedImages) {
      const reader = new FileReader();
      reader.onload = () => {
        this.imagePreviews.push(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  }

  onSubmit() {
    if (this.form.valid) {
      this.articleService.createArticleWithImages(this.form.value, this.selectedImages).subscribe({
        next: (response) => {
          this.toastr.success('Article created successfully!');
          this.router.navigate(['/articles']);
          //this.router.navigate(['/articles', response.id]);
        },
        error: (err) => {
          console.error('Error creating article:', err);

          const errors: string[] = err?.error?.errors || err?.error?.message?.split('\n') || ['Unknown error'];

          errors.forEach(errorMsg => {
            this.toastr.error(errorMsg);
          });
        }
      });
    }
  }
}
