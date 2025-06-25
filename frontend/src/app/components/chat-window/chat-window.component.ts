import {
  AfterViewChecked, AfterViewInit,
  Component,
  ElementRef,
  Input, OnChanges,
  OnDestroy,
  OnInit, SimpleChanges,
  ViewChild
} from '@angular/core';
import { ChatMessage, ChatService } from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { FormsModule } from '@angular/forms';
import { QuillEditorComponent } from 'ngx-quill';
import { DatePipe, NgClass, NgForOf, NgIf } from '@angular/common';
import { PaymentService } from '../../services/payment.service';
import { loadStripe } from '@stripe/stripe-js';

@Component({
  selector: 'app-chat-window',
  templateUrl: './chat-window.component.html',
  standalone: true,
  styleUrls: ['./chat-window.component.scss'],
  imports: [FormsModule, QuillEditorComponent, NgForOf, NgClass, DatePipe, NgIf]
})
export class ChatWindowComponent implements OnInit, AfterViewChecked, OnDestroy, OnChanges, AfterViewInit {
  @Input() chatId!: number;
  @Input() recipientId!: number;
  @Input() articleId!: number;
  @ViewChild('messagesContainer') messagesContainer!: ElementRef;

  messages: ChatMessage[] = [];
  messageText: string = '';
  offerAmount: number = 0;

  currentUserId!: number;
  connected: boolean = false;

  sellerId!: number;
  articlePrice: number = 0;

  maxChars = 200;

  processedOffers: Set<string> = new Set();

  constructor(
    private chatService: ChatService,
    private auth: AuthService,
    private http: HttpClient,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.auth.getUserId();
    this.loadChatData();
  }

  private loadChatData(): void {
    this.http.get<any>(`${environment.backendUrl}/api/chats/info?chatId=${this.chatId}`)
      .subscribe(info => {
        this.articleId = info.articleId;
        this.articlePrice = info.articlePrice;
        this.sellerId = info.sellerId;
        this.recipientId = (this.currentUserId === info.sellerId) ? info.buyerId : info.sellerId;

        this.chatService.connect(
          this.currentUserId,
          this.articleId,
          msg => {
            if (msg.articleId === this.articleId &&
              (msg.senderId === this.recipientId || msg.senderId === this.currentUserId)) {
              this.messages.push(msg);
            }
          },
          () => this.connected = true
        );

        this.http.get<ChatMessage[]>(`${environment.backendUrl}/api/messages?chatId=${this.chatId}`)
          .subscribe(history => {
            this.messages = history;
          });
      });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['chatId'] && !changes['chatId'].firstChange) {
      this.resetChat();
    }
  }

  private resetChat(): void {
    this.chatService.disconnect();
    this.connected = false;
    this.messages = [];

    this.ngOnInit();
  }

  getInitials(name: string): string {
    return name.split(' ').map(w => w.charAt(0)).join('').toUpperCase();
  }

  enforceMaxLength(event: KeyboardEvent): void {
    const plainText = this.messageText?.replace(/<[^>]*>/g, '') ?? '';
    const selectedTextLength = window.getSelection()?.toString().length ?? 0;

    if (
      plainText.length - selectedTextLength >= this.maxChars &&
      event.key.length === 1 &&
      !event.ctrlKey && !event.metaKey
    ) {
      event.preventDefault();
    }
  }

  @ViewChild('editorRef') editorComponent!: QuillEditorComponent;

  editorInitialized = false;

  ngAfterViewChecked(): void {
    if (!this.editorInitialized && this.editorComponent?.quillEditor) {
      const quill = this.editorComponent.quillEditor;
      quill.on('text-change', () => {
        const plainText = quill.getText().replace(/\n/g, '').replace(/\s+$/, '');
        if (plainText.length > this.maxChars) {
          quill.setText(plainText.substring(0, this.maxChars));
        }
        this.messageText = quill.root.innerHTML;
      });

      quill.root.addEventListener('keydown', (event: KeyboardEvent) => {
        if (event.key === 'Enter' && !event.shiftKey) {
          event.preventDefault();
          this.send();
        }
      });
      this.editorInitialized = true;
    }

    if (this.messagesContainer) {
      this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
    }
  }




  async redirectToStripe(sessionId: string): Promise<void> {
    const stripe = await loadStripe(environment.stripePublicKey);
    if (stripe) {
      await stripe.redirectToCheckout({ sessionId });
    }
  }

  getPlainTextLength(): number {
    return this.messageText?.replace(/<[^>]*>/g, '').length ?? 0;
  }

  send(): void {
    const quill = this.editorComponent?.quillEditor;
    if (!quill) return;

    const plainText = quill.getText().trim();
    const htmlContent = quill.root.innerHTML.trim();

    if (!plainText) return;

    const msg: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: htmlContent,
      type: 'TEXT',
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(msg);
    quill.setText('');
  }

  isSystem(m: ChatMessage): boolean {
    return ['OFFER_ACCEPTED','OFFER_DECLINED','PAYMENT_LINK'].includes(m.type ?? '');
  }


  sendOffer(): void {
    if (!this.canSendOffer()) return;

    const usedAmount = this.offerAmount > 0 ? this.offerAmount : this.articlePrice;

    const offerMessage: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: `Offered €${usedAmount}`,
      type: 'OFFER',
      offerAmount: usedAmount,
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(offerMessage);
    this.offerAmount = 0;
  }


  acceptOffer(msg: ChatMessage) {
    this.processedOffers.add(msg.timestamp);

    const acceptedMessage: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: msg.senderId,
      articleId: msg.articleId,
      type: 'OFFER_ACCEPTED',
      content: `Accepted offer of €${msg.offerAmount}`,
      timestamp: new Date().toISOString()
    };
    this.chatService.sendMessage(acceptedMessage);

    const successUrl = `${window.location.origin}#/articles`;
    const failureUrl = window.location.href;
    const articleId = msg.articleId ?? this.articleId;

    this.paymentService.createStripeCheckoutSession(
      articleId,
      msg.senderId,
      successUrl,
      failureUrl,
      msg.offerAmount!
    ).subscribe(response => {
      const paymentMsg: ChatMessage = {
        senderId: this.currentUserId,
        recipientId: msg.senderId,
        articleId: articleId,
        type: 'PAYMENT_LINK',
        content: 'Click to pay',
        stripeUrl: response.sessionId,
        timestamp: new Date().toISOString()
      };
      this.chatService.sendMessage(paymentMsg);
    });
  }

  declineOffer(msg: ChatMessage) {
    this.processedOffers.add(msg.timestamp);

    const declinedMessage: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: msg.senderId,
      articleId: msg.articleId,
      type: 'OFFER_DECLINED',
      content: 'Offer declined',
      timestamp: new Date().toISOString()
    };
    this.chatService.sendMessage(declinedMessage);
  }

  isOfferProcessed(msg: ChatMessage): boolean {
    return this.processedOffers.has(msg.timestamp);
  }

  ngOnDestroy(): void {
    this.chatService.disconnect();
  }

  canSendOffer(): boolean {
    return this.currentUserId === this.sellerId;
  }

  isBuyer(): boolean {
    return this.currentUserId !== this.sellerId;
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };

  ngAfterViewInit(): void {
  }
}
