// article-create.component.ts
import { Component } from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import { ArticleService } from '../../../services/article.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-article-create',
  standalone: true,
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './article-create.component.html'
})
export class ArticleCreateComponent {
  form: FormGroup;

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

  onSubmit() {
    if (this.form.valid) {
      console.log('Form Value:', this.form.value);
      this.articleService.createArticle(this.form.value).subscribe({
        next: response => {
          console.log('Article created:', response);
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
