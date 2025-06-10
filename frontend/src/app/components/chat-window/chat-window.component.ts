import { Component, Input, OnInit } from '@angular/core';
import {ChatMessage, ChatService} from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import {FormsModule} from "@angular/forms";
import {QuillEditorComponent} from "ngx-quill";
import {NgForOf} from "@angular/common";
import {HttpClient} from "@angular/common/http";
import {environment} from "../../../environments/environment";

@Component({
  selector: 'app-chat-window',
  templateUrl: './chat-window.component.html',
  standalone: true,
  imports: [
    FormsModule,
    QuillEditorComponent,
    NgForOf
  ],
  styleUrls: ['./chat-window.component.scss']
})
export class ChatWindowComponent implements OnInit {
  @Input() recipientId!: number;
  @Input() articleId!: number;

  @Input() key: number = 0;

  messages: ChatMessage[] = [];
  messageText: string = '';
  currentUserId!: number;

  constructor(private chatService: ChatService, private auth: AuthService, private http: HttpClient) {}

  ngOnInit(): void {
    this.currentUserId = this.auth.getUserId();

    this.http.get<ChatMessage[]>(
      `${environment.backendUrl}/api/messages`
      + `?user1=${this.currentUserId}`
      + `&user2=${this.recipientId}`
      + `&article=${this.articleId}`
    ).subscribe(history => {
      this.messages = history;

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
        }
      );
    });
  }

  send(): void {
    const recipientId = this.currentUserId === this.recipientId
      ? this.messages.find(m => m.senderId !== this.currentUserId)?.senderId ?? this.recipientId
      : this.recipientId;

    const msg: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: recipientId,
      articleId: this.articleId,
      content: this.messageText,
      timestamp: new Date().toISOString()
    };

    this.chatService.sendMessage(msg);
    this.messages.push(msg);
    this.messageText = '';
  }


  quillModules = {
    toolbar: [
      ['bold', 'italic', 'underline'],
      [{ list: 'ordered' }, { list: 'bullet' }],
      ['emoji'],
    ],
  };
}
