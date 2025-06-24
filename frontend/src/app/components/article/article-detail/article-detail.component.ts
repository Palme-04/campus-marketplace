import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {ActivatedRoute, Router, RouterModule} from "@angular/router";
import {ArticleDetailDto, ArticleService} from "../../../services/article.service";
import {WishlistService} from "../../../services/wishlist.service";
import { environment } from '../../../../environments/environment';
import {AuthService} from "../../../services/auth.service";
import {UserService} from "../../../services/user.service";
import {PaymentService} from "../../../services/payment.service";
import {loadStripe} from "@stripe/stripe-js";
import {ToastrService} from "ngx-toastr";
import {ReportService} from "../../../services/report.service";
import {FormsModule} from "@angular/forms";
import {HttpClient} from "@angular/common/http";
import {CategoryLabelPipe} from "../../../utils/category-labels";
import {CdkTrapFocus} from "@angular/cdk/a11y";

@Component({
  selector: 'app-article-detail',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, CategoryLabelPipe, CdkTrapFocus],
  templateUrl: './article-detail.component.html',
  styleUrl: './article-detail.component.scss'
})
export class ArticleDetailComponent implements OnInit {
  article: ArticleDetailDto | null = null;
  isInWishlist: boolean = false;
  backendUrl = environment.backendUrl;
  currentUserId: number | null = null;
  canEdit: boolean = false;
  isOwnArticle: boolean = false;
  stripeAccountSetupComplete: boolean = true;
  isLoggedIn: boolean = false;

  modalOpen = false;
  reportViolations = ['Inappropriate Content', 'Fraudulent Activity', 'Harassment / Spam', 'Prohibited Items'];
  selectedViolations: boolean[] = new Array(4).fill(false);
  reportMessage: string = '';

  constructor(
    private route: ActivatedRoute,
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService,
    private toastr: ToastrService,
    private userService: UserService,
    private paymentService: PaymentService,
    private reportService: ReportService,
    private router: Router,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getUserId();

    if (this.currentUserId) {
      this.isLoggedIn = true;
    }

    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.articleService.getArticleById(id).subscribe(dto => {
      this.article = dto;

      this.canEdit = (this.currentUserId === dto.seller.id);


      if (this.authService.getCurrentUserEmail() == this.article.seller.email) {
        this.isOwnArticle = true;

      }

      if (this.isLoggedIn) {
        this.wishlistService.getArticlesInWishlist().subscribe(wishlist => {
          this.isInWishlist = wishlist.some(a => a.id === dto.id);
        });


      this.paymentService.isStripeAccountOnboardingCompleteForUserById(this.article.seller.id).subscribe(isComplete => {
          this.stripeAccountSetupComplete = isComplete;
        }
      )
    }
    });


  }

  toggleWishlist(): void {
    if (!this.article) return;

    const articleId = this.article.id;

    if (this.isInWishlist) {
      this.wishlistService.removeArticleFromWishlistById(articleId).subscribe(() => {
        this.isInWishlist = false;
      });
    } else {
      this.wishlistService.addArticleToWishlistById(articleId).subscribe(() => {
        this.isInWishlist = true;
      });
    }
  }

  selectedImageIndex = 0;

  prevImage(): void {
    if (this.article) {
      this.selectedImageIndex =
        (this.selectedImageIndex - 1 + this.article.imageFilenames.length) % this.article.imageFilenames.length;
    }
  }

  nextImage(): void {
    if (this.article) {
      this.selectedImageIndex =
        (this.selectedImageIndex + 1) % this.article.imageFilenames.length;
    }
  }

  canBuy(): boolean {
    return this.article.seller.id != this.currentUserId && this.stripeAccountSetupComplete
  }

  buyProduct() {

  }

  openReportModal(): void {
    this.modalOpen = true;
    this.selectedViolations = [false, false, false, false];
    this.reportMessage = '';
  }

  closeReportModal(): void {
    this.modalOpen = false;
  }

  onViolationToggle(index: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    this.selectedViolations[index] = checkbox.checked;
  }

  submitReport(): void {
    if (!this.article) return;

    const dto = {
      reportedId: this.article.seller.id,
      reportMessage: this.reportMessage,
      violationInappropriateContent: this.selectedViolations[0],
      violationFraudulentActivity: this.selectedViolations[1],
      violationHarassmentSpam: this.selectedViolations[2],
      violationProhibitedItems: this.selectedViolations[3],
      articleId: this.article.id
    };

    this.reportService.createReport(dto).subscribe({
      next: () => {
        this.toastr.success("Report successfully submitted!");
      },
      error: err => {
        console.error("Error submitting report:", err);
        this.toastr.error("Failed to submit report.");
      }
    });

    this.closeReportModal();
  }

  contactSeller(): void {
    this.http.post<number>(`${environment.backendUrl}/api/chats/start`, null, {
      params: { articleId: this.article!.id.toString() }
    }).subscribe(() => {
      this.router.navigate(['/chats'], {
        state: {
          recipientId: this.article!.seller.id,
          articleId: this.article!.id
        }
      });
    });


  }
}
