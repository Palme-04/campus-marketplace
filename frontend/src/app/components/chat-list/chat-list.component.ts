import { Component, Input, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { environment } from '../../../environments/environment';
import { ChatWindowComponent } from '../chat-window/chat-window.component';
import { NgForOf, NgIf } from '@angular/common';
import { ReportService, ReportCreateDto } from '../../services/report.service';
import { FormsModule } from "@angular/forms";
import {ToastrService} from "ngx-toastr";
import {CdkTrapFocus} from "@angular/cdk/a11y";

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
  imports: [NgForOf, NgIf, ChatWindowComponent, FormsModule, CdkTrapFocus],
})
export class ChatListComponent implements OnInit {
  chats: ChatOverview[] = [];
  selectedChat: ChatOverview | null = null;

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
    private reportService: ReportService,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    const recipientId = history.state?.recipientId as number | undefined;
    const articleId = history.state?.articleId as number | undefined;

    this.loadChatsAndSelect(recipientId, articleId);
  }


  private loadChatsAndSelect(recipientId?: number, articleId?: number): void {
    this.http.get<ChatOverview[]>(`${environment.backendUrl}/api/chats`).subscribe(data => {
      this.chats = data;

      if (recipientId && articleId) {
        const match = this.chats.find(c =>
          c.conversationPartnerId === recipientId && c.articleId === articleId
        );

        if (match) {
          this.selectedChat = match;
        } else {
          this.selectedChat = {
            chatId: -1,
            articleId,
            articleTitle: 'New Chat',
            conversationPartnerId: recipientId,
            conversationPartnerUsername: 'User'
          };
        }
      }
    });
  }


  openChat(chat: ChatOverview) {
    if (this.selectedChat?.chatId !== chat.chatId) {
      this.selectedChat = chat;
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

    this.reportService.createReport(dto).subscribe({
      next: () => {
        this.closeReportModal();
        this.toastr.success(
          'Report submitted – thank you for helping us keep the community safe!',
          'Report sent',
          { timeOut: 4000 }
        );                                    // ⬅ success toast
      },
      error: () => {
        this.toastr.error(
          'Sorry, something went wrong. Please try again later.',
          'Could not send report'
        );                                    // ⬅ failure toast
      }
    });
  }

  get selectedChatKey(): string {
    return `${this.selectedChat?.conversationPartnerId ?? 0}-${this.selectedChat?.articleId ?? 0}`;
  }
}
