import {
  Component, OnInit, ViewChild, AfterViewChecked
} from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { QuillEditorComponent } from 'ngx-quill';
import { ToastrService } from 'ngx-toastr';

import { ArticleService } from '../../../services/article.service';
import { UserService } from '../../../services/user.service';
import { PaymentService } from '../../../services/payment.service';
import { StripeAccountSetupComponent } from '../../stripe/stripe-account-setup/stripe-account-setup.component';
import { ArticleCategory } from '../../../dtos/article-category';
import { CategoryLabelPipe } from '../../../utils/category-labels';

@Component({
  selector: 'app-article-create',
  standalone: true,
  templateUrl: './article-create.component.html',
  styleUrls: ['./article-create.component.scss'],
  imports: [
    ReactiveFormsModule,
    CommonModule,
    QuillEditorComponent,
    StripeAccountSetupComponent,
    CategoryLabelPipe
  ]
})
export class ArticleCreateComponent
  implements OnInit, AfterViewChecked {

  form: FormGroup;
  selectedImages: File[] = [];
  imagePreviews: string[] = [];

  articleCategories = Object.values(ArticleCategory);
  stripeAccountSetupComplete = true;

  /* ---------- Quill handling ------------------------------------ */
  readonly maxChars = 200;
  @ViewChild('editorRef') editor!: QuillEditorComponent;
  private editorReady = false;

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'],
      [{ list: 'ordered' }, { list: 'bullet' }]]
  };

  /* ---------- ctor / lifecycle ---------------------------------- */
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

  ngOnInit(): void {
    this.paymentService
      .isStripeAccountOnboardingCompleteForCurrentUser()
      .subscribe(isComplete => this.stripeAccountSetupComplete = isComplete);
  }

  /* ---------- Quill character-limit ----------- */
  ngAfterViewChecked(): void {
    if (!this.editorReady && this.editor?.quillEditor) {
      const quill = this.editor.quillEditor;

      /* live clamping like in chat ------------------------------- */
      quill.on('text-change', () => {
        const plain = quill.getText().replace(/\n/g, '').replace(/\s+$/, '');
        if (plain.length > this.maxChars) {
          quill.setText(plain.substring(0, this.maxChars));
        }
        /* push the trimmed HTML into the reactive form: */
        //this.form.get('description')?.setValue(quill.root.innerHTML);
      });

      /* stop further key presses once limit reached -------------- */
      quill.root.addEventListener('keydown', (e: KeyboardEvent) => {
        const plain = this.getPlainTextLength();
        const selection = window.getSelection()?.toString().length ?? 0;

        if (
          plain - selection >= this.maxChars &&
          e.key.length === 1 && !e.ctrlKey && !e.metaKey
        ) {
          e.preventDefault();
        }
      });

      this.editorReady = true;
    }
  }



  getPlainTextLength(): number {
    const quill = this.editor?.quillEditor;
    return quill?.getText().replace(/\s+$/, '').length ?? 0;
  }

  enforceMaxLength(event: KeyboardEvent): void {
    const quill = this.editor.quillEditor;
    if (!quill) return;

    const plainText = quill.getText().replace(/\s+$/, '');
    const selection = quill.getSelection();
    const selectedLength = selection?.length ?? 0;

    if (
      plainText.length - selectedLength >= this.maxChars &&
      event.key.length === 1 && // only printable
      !event.ctrlKey && !event.metaKey
    ) {
      event.preventDefault();
    }
  }


  getDescriptionPlainLength(): number {
    const html: string = this.form.get('description')?.value || '';
    return html.replace(/<[^>]*>/g, '').length;
  }

  /* ---------- images ------------------------------------------- */
  onImageSelected(e: Event): void {
    const input = e.target as HTMLInputElement;
    if (!input.files) {
      return;
    }

    this.selectedImages = Array.from(input.files);
    this.imagePreviews = [];

    for (const f of this.selectedImages) {
      const reader = new FileReader();
      reader.onload = () =>
        this.imagePreviews.push(reader.result as string);
      reader.readAsDataURL(f);
    }
  }

  /* ---------- submit ------------------------------------------- */
  onSubmit(): void {
    if (this.form.invalid) {
      return;
    }

    this.articleService
      .createArticleWithImages(this.form.value, this.selectedImages)
      .subscribe({
        next: () => {
          this.toastr.success('Article created successfully!');
          this.router.navigate(['/articles']);
        },
        error: err => {
          const msgs = err?.error?.errors
            ?? err?.error?.message?.split('\n')
            ?? ['Unknown error'];
          msgs.forEach((m: string) => this.toastr.error(m));
        }
      });
  }
}
