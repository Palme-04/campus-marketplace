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
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';

@Component({
  selector: 'app-chat-window',
  templateUrl: './chat-window.component.html',
  standalone: true,
  styleUrls: ['./chat-window.component.scss'],
  imports: [FormsModule, QuillEditorComponent, NgForOf, NgClass, DatePipe, NgIf]
})
export class ChatWindowComponent implements OnInit, AfterViewChecked, OnDestroy {
  @Input() recipientId!: number;
  @Input() articleId!: number;
  @ViewChild('messagesContainer') messagesContainer!: ElementRef;

  messages: ChatMessage[] = [];
  messageText: string = '';
  currentUserId!: number;
  connected: boolean = false;

  constructor(
      private chatService: ChatService,
      private auth: AuthService,
      private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.auth.getUserId();

    this.chatService.connect(
        this.currentUserId,
        this.articleId,
        msg => {
          if (
              msg.articleId === this.articleId &&
              (msg.senderId === this.recipientId || msg.senderId === this.currentUserId)
          ) {
            this.messages.push(msg);
          }
        },
        () => {
          this.connected = true;
        }
    );

    this.http.get<ChatMessage[]>(
        `${environment.backendUrl}/api/messages?user1=${this.currentUserId}&user2=${this.recipientId}&article=${this.articleId}`
    ).subscribe(history => {
      this.messages = history;
    });
  }

  ngAfterViewChecked(): void {
    if (this.messagesContainer) {
      this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
    }
  }

  getInitials(name: string): string {
    return '?';
  }

  onEditorKeydown(event: KeyboardEvent) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  send(): void {
    if (!this.messageText.trim()) return;

    const msg: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: this.messageText,
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(msg);
    this.messageText = '';
  }

  onEnter(event: KeyboardEvent) {
    if (!event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  ngOnDestroy(): void {
    this.chatService.disconnect();
  }

  quillModules = {
    toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }]]
  };
}
