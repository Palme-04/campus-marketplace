
import {Component, input, OnInit} from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ArticleService } from '../../../services/article.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import {ToastrService} from "ngx-toastr";
import {UserService} from "../../../services/user.service";
import {StripeAccountSetupComponent} from "../../stripe/stripe-account-setup/stripe-account-setup.component";
import {PaymentService} from "../../../services/payment.service";
import {QuillEditorComponent} from "ngx-quill";
import {ArticleCategory} from "../../../dtos/article-category";
import {CategoryLabelPipe} from "../../../utils/category-labels";

@Component({
  selector: 'app-article-create',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, StripeAccountSetupComponent, QuillEditorComponent, CategoryLabelPipe],
  templateUrl: './article-create.component.html',
  styleUrls: ['./article-create.component.scss']
})
export class ArticleCreateComponent implements OnInit{
  form: FormGroup;
  selectedImages: File[] = [];
  imagePreviews: string[] = [];
  stripeAccountSetupComplete: boolean = true;
  articleCategories = Object.values(ArticleCategory);

  constructor(
      private fb: FormBuilder,
      private articleService: ArticleService,
      private router: Router,
      private toastr: ToastrService,
      private userService: UserService,
      private paymentService: PaymentService
  ) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      price: [null, [Validators.required, Validators.min(0.01)]],
      category: ['', Validators.required]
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

  ngOnInit(): void {
    this.paymentService.isStripeAccountOnboardingCompleteForCurrentUser().subscribe(isComplete => {
        this.stripeAccountSetupComplete = isComplete;
      }
    )
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };
}
