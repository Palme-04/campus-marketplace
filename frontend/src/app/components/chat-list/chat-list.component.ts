import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { environment } from '../../../environments/environment';
import { ChatWindowComponent } from '../chat-window/chat-window.component';
import { NgForOf, NgIf } from '@angular/common';

export interface ChatOverview {
  chatId: number;
  articleId: number;
  articleTitle: string;
  conversationPartnerId: number;
  conversationPartnerUsername: string;
}

@Component({
  selector: 'app-chat-list',
  templateUrl: './chat-list.component.html',
  standalone: true,
  styleUrls: ['./chat-list.component.scss'],
  imports: [NgForOf, NgIf, ChatWindowComponent],
})
export class ChatListComponent implements OnInit {
  chats: ChatOverview[] = [];
  selectedChat: ChatOverview | null = null;

  constructor(
      private http: HttpClient,
      private auth: AuthService,
      private route: ActivatedRoute,
      private router: Router
  ) {}

  ngOnInit() {
    // Reagiere reaktiv auf Navigation innerhalb der gleichen Komponente
    this.route.paramMap.subscribe(() => {
      this.loadChatsAndSelect();
    });
  }

  private loadChatsAndSelect(): void {
    const recipientId = Number(this.route.snapshot.paramMap.get('recipientId'));
    const articleId = Number(this.route.snapshot.paramMap.get('articleId'));

    this.http.get<ChatOverview[]>(`${environment.backendUrl}/api/chats`).subscribe(data => {
      this.chats = data;

      const matching = data.find(
          c => c.conversationPartnerId === recipientId && c.articleId === articleId
      );

      if (matching) {
        this.selectedChat = matching;
      } else if (recipientId && articleId) {
        this.selectedChat = {
          chatId: -1,
          articleId,
          articleTitle: 'Neuer Chat',
          conversationPartnerId: recipientId,
          conversationPartnerUsername: 'Unbekannt'
        };
      } else {
        this.selectedChat = null;
      }
    });
  }

  openChat(chat: ChatOverview) {
    if (
        chat.conversationPartnerId !== this.selectedChat?.conversationPartnerId ||
        chat.articleId !== this.selectedChat?.articleId
    ) {
      this.selectedChat = null; // trick: force refresh
      this.router.navigate(['/chats', chat.conversationPartnerId, chat.articleId]);
    }
  }

  get selectedChatKey(): string {
    return `${this.selectedChat?.conversationPartnerId ?? 0}-${this.selectedChat?.articleId ?? 0}`;
  }
}
