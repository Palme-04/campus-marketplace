import {Component, OnInit} from '@angular/core';
import {ReportDetail, ReportListEntry, ReportService, ReportUpdateDto} from "../../../services/report.service";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {RouterLink} from "@angular/router";
import {ReportStatus} from "../../../dtos/report-status";
import {AdminService} from "../../../services/admin.service";
import {ChatMessage} from "../../../services/chat.service";
import {forkJoin, map} from "rxjs";
import {AdminArticleService} from "../../../services/admin-article.service";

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
  details:  Record<number, ReportDetail[]> = {};
  userNames: Record<number, string> = {};
  articleTitles: Record<number, string> = {};
  chatMessages: Record<number, ChatMessage[]> = {};
  individualReports: ReportDetail[] = [];

  constructor(
      private svc: ReportService,
      private adminService: AdminService,
      private adminArticleService: AdminArticleService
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
        for (const user of users) {
          this.userNames[user.id] = user.username;
        }
      },
      error: err => console.error('Failed to load users', err)
    });
    this.adminArticleService.getAllArticles().subscribe({
      next: articles => {
        for (const article of articles) {
          this.articleTitles[article.id] = article.title;
        }
      },
      error: err => console.error('Failed to load users', err)
    });
    this.svc.getAllReports().subscribe({ //to be swapped with new search
      next: summaries => {
        const ids = summaries.map(r => r.reportedId);
        const observables = ids.map(id => this.svc.getReportsForUser(id).pipe(
          map(reports => reports.map(detail => ({
            ...detail,
            reportedId: id
          })))
        ));
        forkJoin(observables).subscribe(detailsArrays => {
          this.individualReports = detailsArrays.flat();
        });
      },
      error: err => console.error('Failed to load reports', err)
    });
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
