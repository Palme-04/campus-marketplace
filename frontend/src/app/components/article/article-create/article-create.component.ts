import { Component } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ArticleService } from '../../../services/article.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-article-create',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './article-create.component.html'
})
export class ArticleCreateComponent {
  form: FormGroup;
  selectedImages: File[] = [];

  constructor(
      private fb: FormBuilder,
      private articleService: ArticleService,
      private router: Router
  ) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      price: [null, [Validators.required, Validators.min(0.01)]]
    });
  }

  onImageSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    const files = Array.from(input.files).slice(0, 5);
    this.selectedImages = files;
  }

  onSubmit() {
    if (this.form.valid) {
      this.articleService.createArticleWithImages(this.form.value, this.selectedImages).subscribe({
        next: response => {
          alert('Artikel erfolgreich erstellt!');
          this.router.navigate(['/articles', response.id]);
        },
        error: err => {
          console.error('Error creating article:', err);
          alert('Fehler beim Erstellen: ' + (err.error?.message ?? 'Unbekannter Fehler'));
        }
      });
    }
  }
}
