import {
  AfterViewChecked,
  Component,
  ElementRef,
  Input,
  OnDestroy,
  OnInit,
  ViewChild
} from '@angular/core';
import { ChatMessage, ChatService } from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { FormsModule } from '@angular/forms';
import { QuillEditorComponent } from 'ngx-quill';
import {DatePipe, JsonPipe, NgClass, NgForOf, NgIf} from '@angular/common';
import { PaymentService } from '../../services/payment.service';
import { loadStripe } from '@stripe/stripe-js';

export interface PaymentRequest {
  productId: number;
  sellerId: number;
  successUrl: string;
  failureUrl: string;
  negotiatedPrice: number;
}
@Component({
  selector: 'app-chat-window',
  templateUrl: './chat-window.component.html',
  standalone: true,
  styleUrls: ['./chat-window.component.scss'],
  imports: [FormsModule, QuillEditorComponent, NgForOf, NgClass, DatePipe, NgIf, JsonPipe]
})
export class ChatWindowComponent implements OnInit, AfterViewChecked, OnDestroy {
  @Input() recipientId!: number;
  @Input() articleId!: number;
  @ViewChild('messagesContainer') messagesContainer!: ElementRef;

  messages: ChatMessage[] = [];
  messageText: string = '';
  currentUserId!: number;
  connected: boolean = false;
  offerAmount: number = 0;

  constructor(
    private chatService: ChatService,
    private auth: AuthService,
    private http: HttpClient,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.auth.getUserId();
    console.log('[INIT] Current user ID:', this.currentUserId);

    this.chatService.connect(
      this.currentUserId,
      this.articleId,
      msg => {
        console.log('[WS] Received message:', msg);
        console.log('[WS] Types → senderId:', typeof msg.senderId, '| recipientId:', typeof msg.recipientId, '| currentUserId:', typeof this.currentUserId);

        console.log('[WS] msg.type =', msg.type, '| typeof =', typeof msg.type);

        if (
          msg.articleId === this.articleId &&
          (msg.senderId === this.recipientId || msg.senderId === this.currentUserId)
        ) {
          console.log('[WS] Message accepted into display list');
          this.messages.push(msg);
        } else {
          console.log('[WS] Message ignored (wrong article/user)');
        }

        if (msg.type === 'OFFER') {
          const isOwn = msg.senderId === this.currentUserId;
          console.log(`[OFFER] Incoming offer. senderId=${msg.senderId}, me=${this.currentUserId}, isOwn=${isOwn}`);
        }
      },
      () => {
        this.connected = true;
        console.log('[WS] Connected to WebSocket');
      }
    );

    this.http.get<ChatMessage[]>(
      `${environment.backendUrl}/api/messages?user1=${this.currentUserId}&user2=${this.recipientId}&article=${this.articleId}`
    ).subscribe(history => {
      console.log('[HTTP] Loaded message history:', history);
      this.messages = history;
    });
  }


  ngAfterViewChecked(): void {
    if (this.messagesContainer) {
      this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
    }
  }

  getInitials(name: string): string {
    return name.split(' ').map(w => w.charAt(0)).join('').toUpperCase();
  }

  onEditorKeydown(event: KeyboardEvent) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  async redirectToStripe(sessionId: string): Promise<void> {
    const stripe = await loadStripe(environment.stripePublicKey);
    if (stripe) {
      await stripe.redirectToCheckout({ sessionId });
    }
  }

  send(): void {
    if (!this.messageText.trim()) return;

    const msg: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: this.messageText,
      type: 'TEXT',
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(msg);
    this.messageText = '';
  }

  sendOffer(amount: number): void {
    if (!amount || amount <= 0) return;

    const offerMessage: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: `Offered €${amount}`,
      type: 'OFFER',
      offerAmount: amount,
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(offerMessage);
  }

  acceptOffer(msg: ChatMessage) {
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

    this.paymentService.createStripeCheckoutSession(
      msg.articleId,
      msg.senderId, // Verkäufer ist der ursprüngliche Anbieter
      successUrl,
      failureUrl,
      msg.offerAmount!
    ).subscribe(response => {
      const paymentMsg: ChatMessage = {
        senderId: this.currentUserId,
        recipientId: msg.senderId,
        articleId: msg.articleId,
        type: 'PAYMENT_LINK',
        content: 'Click to pay',
        stripeUrl: response.sessionId,
        timestamp: new Date().toISOString()
      };
      this.chatService.sendMessage(paymentMsg);
    });


  }

  declineOffer(msg: ChatMessage) {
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

  ngOnDestroy(): void {
    this.chatService.disconnect();
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };
}
