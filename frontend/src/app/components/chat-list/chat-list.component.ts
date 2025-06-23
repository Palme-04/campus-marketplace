import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { environment } from '../../../environments/environment';
import { ChatWindowComponent } from '../chat-window/chat-window.component';
import { NgForOf, NgIf } from '@angular/common';
import { ReportService, ReportCreateDto } from '../../services/report.service';
import {FormsModule} from "@angular/forms"; // ggf. Pfad anpassen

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
  imports: [NgForOf, NgIf, ChatWindowComponent, FormsModule],
})
export class ChatListComponent implements OnInit {
  chats: ChatOverview[] = [];
  selectedChat: ChatOverview | null = null;

  // Report modal state
  modalOpen = false;
  reportMessage = '';
  selectedViolations: boolean[] = [false, false, false, false];
  reportTargetUserId: number | null = null;

  reportViolations: string[] = [
    'Inappropriate Content',
    'Fraudulent Activity',
    'Harassment / Spam',
    'Prohibited Items'
  ];

  constructor(
    private http: HttpClient,
    private auth: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private reportService: ReportService
  ) {}

  ngOnInit() {
    this.route.paramMap.subscribe(() => {
      this.loadChatsAndSelect();
    });
  }

  private loadChatsAndSelect(): void {
    const recipientId = Number(this.route.snapshot.paramMap.get('recipientId'));
    const articleId = Number(this.route.snapshot.paramMap.get('articleId'));

    if (recipientId && articleId) {
      this.http.post(`${environment.backendUrl}/api/chats/start`, null, {
        params: {
          articleId: articleId.toString(),
          recipientId: recipientId.toString()
        }
      }).subscribe(() => {
        this.refreshChatList(recipientId, articleId);
      });
    } else {
      this.refreshChatList();
    }
  }

  private refreshChatList(recipientId?: number, articleId?: number) {
    this.http.get<ChatOverview[]>(`${environment.backendUrl}/api/chats`).subscribe(data => {
      this.chats = data;

      const matching = recipientId && articleId
        ? data.find(c => c.conversationPartnerId === recipientId && c.articleId === articleId)
        : null;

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
    console.log('Opening chat with:', chat);
    if (
      chat.conversationPartnerId !== this.selectedChat?.conversationPartnerId ||
      chat.articleId !== this.selectedChat?.articleId
    ) {
      this.selectedChat = null; // force refresh
      this.router.navigate(['/chats', chat.conversationPartnerId, chat.articleId]);
    }
  }

  openReportModal(userId: number) {
    this.modalOpen = true;
    this.reportTargetUserId = userId;
    this.reportMessage = '';
    this.selectedViolations = [false, false, false, false];
  }

  closeReportModal() {
    this.modalOpen = false;
    this.reportTargetUserId = null;
    this.reportMessage = '';
    this.selectedViolations = [false, false, false, false];
  }

  onViolationToggle(index: number, event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedViolations[index] = input.checked;
  }

  submitReport() {
    if (this.reportTargetUserId === null) return;

    const dto: ReportCreateDto = {
      reportedId: this.reportTargetUserId,
      reportMessage: this.reportMessage,
      violationInappropriateContent: this.selectedViolations[0],
      violationFraudulentActivity: this.selectedViolations[1],
      violationHarassmentSpam: this.selectedViolations[2],
      violationProhibitedItems: this.selectedViolations[3],
      chatId: this.selectedChat?.chatId ?? null
    };

    this.reportService.createReport(dto).subscribe(() => {
      this.closeReportModal();
    });
  }

  get selectedChatKey(): string {
    return `${this.selectedChat?.conversationPartnerId ?? 0}-${this.selectedChat?.articleId ?? 0}`;
  }
}
