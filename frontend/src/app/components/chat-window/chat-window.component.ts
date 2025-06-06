import { Component, Input, OnInit } from '@angular/core';
import {ChatMessage, ChatService} from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import {FormsModule} from "@angular/forms";
import {QuillEditorComponent} from "ngx-quill";
import {NgForOf} from "@angular/common";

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

  messages: ChatMessage[] = [];
  messageText: string = '';
  currentUserId!: number;

  constructor(private chatService: ChatService, private auth: AuthService) {}

  ngOnInit(): void {
    this.currentUserId = this.auth.getUserId();

    this.chatService.connect(this.currentUserId, this.articleId, (msg: ChatMessage) => {
      if (
        msg.articleId === this.articleId &&
        (msg.senderId === this.recipientId || msg.senderId === this.currentUserId)
      ) {
        this.messages.push(msg);
      }
    });
  }


  send(): void {
    const msg: ChatMessage = {
      senderId: this.currentUserId,
      recipientId: this.recipientId,
      articleId: this.articleId,
      content: this.messageText,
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
