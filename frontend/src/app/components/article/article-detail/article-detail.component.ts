import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {ActivatedRoute, RouterModule} from "@angular/router";
import {ArticleDetailDto, ArticleService} from "../../../services/article.service";
import {WishlistService} from "../../../services/wishlist.service";
import { environment } from '../../../../environments/environment';
import {AuthService} from "../../../services/auth.service";
import {UserService} from "../../../services/user.service";
import {PaymentService} from "../../../services/payment.service";
import {loadStripe} from "@stripe/stripe-js";
import {ToastrService} from "ngx-toastr";

@Component({
  selector: 'app-article-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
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

  constructor(
    private route: ActivatedRoute,
    private articleService: ArticleService,
    private wishlistService: WishlistService,
    private authService: AuthService,
    private toastr: ToastrService,
    private userService: UserService,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getUserId();

    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.articleService.getArticleById(id).subscribe(dto => {
      this.article = dto;

      this.canEdit = (this.currentUserId === dto.seller.id);


      if ( this.authService.getCurrentUserEmail() == this.article.seller.email){
        this.isOwnArticle = true;

      }

      this.wishlistService.getArticlesInWishlist().subscribe(wishlist => {
        this.isInWishlist = wishlist.some(a => a.id === dto.id);
      });

      this.paymentService.isStripeAccountOnboardingCompleteForUserById(this.article.seller.id).subscribe(isComplete => {
          this.stripeAccountSetupComplete = isComplete;
        }
      )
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
    // const successUrl = `${window.location.origin}#/articles`
    // const failureUrl = window.location.href;
    //   this.paymentService.createStripeCheckoutSession(this.article.id, this.article.seller.id, successUrl, failureUrl).subscribe({
    //     next: async (res) => {
    //       const stripe = await loadStripe(environment.stripePublicKey);
    //       await stripe?.redirectToCheckout({ sessionId: res.sessionId });
    //     },
    //     error: (err) => {
    //       if (err.status === 409) {
    //         // Handle conflict error (e.g. article already reserved)
    //         const message = typeof err.error === 'string' ? err.error : JSON.stringify(err.error);
    //         this.toastr.info(message);
    //         // Show message to user, open modal, etc.
    //       } else {
    //         console.error("Error creating Stripe Checkout Session:", err);
    //       }
    //     }
    //   });
  }
}
