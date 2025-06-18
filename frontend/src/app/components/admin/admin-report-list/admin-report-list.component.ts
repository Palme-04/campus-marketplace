import {Component, OnInit} from '@angular/core';
import {ReportDetail, ReportListEntry, ReportService, ReportUpdateDto} from "../../../services/report.service";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {RouterLink} from "@angular/router";
import {ReportStatus} from "../../../dtos/report-status";
import {AdminService} from "../../../services/admin.service";
import {ChatMessage} from "../../../services/chat.service";

@Component({
  selector: 'app-admin-report-list',
  imports: [
    NgClass,
    RouterLink,
    NgForOf,
    NgIf,
    DatePipe
  ],
  templateUrl: './admin-report-list.component.html',
  standalone: true,
  styleUrl: './admin-report-list.component.scss'
})
export class AdminReportListComponent implements OnInit {
  reports: ReportListEntry[] = [];

  expanded: Record<number, boolean> = {};
  details:  Record<number, ReportDetail[]> = {};
  userNames: Record<number, string> = {};
  chatMessages: Record<number, ChatMessage[]> = {};

  constructor(
      private svc: ReportService,
      private adminService: AdminService
  ) {}

  ngOnInit(): void {
    this.load();
  }

  loadChatMessages(reportId: number) {
    this.svc.getChatMessagesForReport(reportId).subscribe({
      next: (messages) => {
        this.chatMessages[reportId] = messages;
      },
      error: err => {
        console.error('Failed to load chat messages', err);
      }
    });
  }


  load() {
    this.adminService.getAllUsers().subscribe({
      next: users => {
        this.userNames = {};
        for (const user of users) {
          this.userNames[user.id] = user.username;
        }

        this.svc.getAllReports().subscribe({
          next: data => {
            this.reports = data;
          },
          error: err => console.error('Failed to load reports', err)
        });
      },
      error: err => console.error('Failed to load users', err)
    });
  }

  toggleDetails(reportedId: number) {
    this.expanded[reportedId] = !this.expanded[reportedId];
    if (this.expanded[reportedId] && !this.details[reportedId]) {
      this.svc.getReportsForUser(reportedId)
        .subscribe(list => this.details[reportedId] = list);
    }
  }

  resolve(report: ReportListEntry) {
    if (report.status === ReportStatus.PENDING) {
      const dto: ReportUpdateDto = {
        reportedId:    report.reportedId,
        reportMessage: report.reportMessage,
        status:        ReportStatus.RESOLVED
      };
      this.svc.updateStatus(dto).subscribe({
        next: updated => {
          report.status = updated.status;
        },
        error: err => {
          console.error('Failed to update report status', err);
        }
      });
    }
  }

  resolveSingle(detail: ReportDetail, reportedId: number) {
    if (detail.status !== ReportStatus.PENDING) return;
    const dto = { id: detail.id, status: ReportStatus.RESOLVED };
    this.svc.updateStatusById(dto).subscribe({
      next: () => {
        detail.status = ReportStatus.RESOLVED;

        const allResolved = this.details[reportedId]
            .every(d => d.status === ReportStatus.RESOLVED);

        if (allResolved) {
          const summary = this.reports
              .find(r => r.reportedId === reportedId);
          if (summary && summary.status === ReportStatus.PENDING) {
            this.resolve(summary);
          }
        }
      },
      error: err => console.error('Failed to update report', err)
    });
  }

  protected readonly ReportStatus = ReportStatus;
}
