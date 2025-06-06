// chat-list.component.ts
import {Component, OnInit} from '@angular/core';
import {ChatWindowComponent} from "../chat-window/chat-window.component";
import {HttpClient} from "@angular/common/http";
import {AuthService} from "../../services/auth.service";
import {environment} from "../../../environments/environment";
import {NgForOf, NgIf} from "@angular/common";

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
  imports: [
    ChatWindowComponent,
    NgForOf,
    NgIf
  ],
  styleUrls: ['./chat-list.component.scss']
})
export class ChatListComponent implements OnInit {
  chats: ChatOverview[] = [];
  selectedChat: ChatOverview | null = null;

  constructor(private http: HttpClient, private auth: AuthService) {}

  ngOnInit() {
    this.http.get<ChatOverview[]>(`${environment.backendUrl}/api/chats`)
      .subscribe(data => this.chats = data);
  }

  openChat(chat: ChatOverview) {
    this.selectedChat = chat;
  }
}
