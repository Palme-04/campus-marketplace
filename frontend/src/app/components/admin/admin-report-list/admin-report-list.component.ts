import {Component, OnInit} from '@angular/core';
import {ReportDetail, ReportListEntry, ReportService, ReportUpdateDto} from "../../../services/report.service";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {RouterLink} from "@angular/router";
import {ReportStatus} from "../../../dtos/report-status";
import {AdminService} from "../../../services/admin.service";
import {ChatMessage} from "../../../services/chat.service";
import {AdminArticleService} from "../../../services/admin-article.service";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'app-admin-report-list',
  imports: [
    NgClass,
    RouterLink,
    NgForOf,
    NgIf,
    DatePipe,
    FormsModule,
    ReactiveFormsModule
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

  // collapsible search input
  isSearchOpen = false;

  // sorting
  sortBy: string = "created_at";
  sortOrder: string = "desc";
  sortByAndOrder: string = "created_at_desc";

  // search input
  onlyShowUnresolved: boolean = false;
  newestFirst: boolean = true;
  onlyShowIfInappropriateContent: boolean = false;
  onlyShowIfFraudulentActivity: boolean = false;
  onlyShowIfHarassment: boolean = false;
  onlyShowIfProhibitedItems: boolean = false;
  page: number = 0;
  pageSize: number = 5;

  // Pagination
  totalNumberOfArticles: number;
  totalNumberOfPages: number;
  paginationArray: number[];
  numberToShow: number = 3;





  constructor(
      private svc: ReportService,
      private adminService: AdminService,
      private adminArticleService: AdminArticleService
  ) {}

  ngOnInit(): void {
    this.load();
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
    this.reloadReports()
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

  reloadReportsForSorting(sortByAndOrder: string): void {
    this.sortByAndOrder = sortByAndOrder;
    this.page = 0;

    switch (sortByAndOrder) {
      case 'created_at_desc':
        this.sortBy = "created_at";
        this.sortOrder = "desc";
        this.newestFirst = true;
        break;
      case 'created_at_asc':
        this.sortBy = "created_at";
        this.sortOrder = "asc";
        this.newestFirst = false;
        break;
    }

    this.reloadReports();
  }

  reloadReportsForPageSize(pageSize: number): void {
    this.pageSize = pageSize;
    this.page = 0;
    this.reloadReports();
  }

  reloadReportsForPage(page: number): void {
    if (this.page !== page) {
      this.page = page;
      this.reloadReports();
    }
  }


  reloadReports(): void {
    this.svc.search(
      this.onlyShowUnresolved,
      this.newestFirst,
      this.onlyShowIfInappropriateContent,
      this.onlyShowIfFraudulentActivity,
      this.onlyShowIfHarassment,
      this.onlyShowIfProhibitedItems,
      this.page,
      this.pageSize
    ).subscribe({
      next: searchResults => {
        this.totalNumberOfArticles = searchResults.totalCount;
        this.constructPaginationNumbers();
        this.individualReports = searchResults.reports.map(report => ({
          ...report,
          violations: [
            ...(report.violationInappropriateContent ? ['Inappropriate Content'] : []),
            ...(report.violationFraudulentActivity ? ['Fraudulent Activity'] : []),
            ...(report.violationHarassmentSpam ? ['Harassment or Spam'] : []),
            ...(report.violationProhibitedItems ? ['Prohibited Items'] : [])
          ]
        }));
        console.log(searchResults.reports);
        console.log(this.individualReports[1].violations);
      },
      error: err => {
        console.error('Failed to load report list', err);
      }
    })
  }


  onFilterSubmit(onlyShowUnresolved: boolean,onlyShowIfInappropriateContent: boolean,onlyShowIfFraudulentActivity: boolean,onlyShowIfHarassment: boolean, onlyShowIfProhibitedItems:boolean): void {
    this.onlyShowUnresolved = onlyShowUnresolved;
    this.onlyShowIfInappropriateContent = onlyShowIfInappropriateContent;
    this.onlyShowIfFraudulentActivity = onlyShowIfFraudulentActivity;
    this.onlyShowIfHarassment = onlyShowIfHarassment;
    this.onlyShowIfProhibitedItems = onlyShowIfProhibitedItems;
    this.reloadReports()
  }

  constructPaginationNumbers(): void {
    console.log(this.paginationArray + " before constructPaginationNumbers");
    this.totalNumberOfPages = Math.ceil(this.totalNumberOfArticles / this.pageSize);
    const totalPages = this.totalNumberOfPages;
    const currentPage = this.page;

    let start = Math.max(currentPage - Math.floor(this.numberToShow / 2), 0);
    let end = start + this.numberToShow;

    if (end > totalPages) {
      end = totalPages;
      start = Math.max(end - this.numberToShow, 0);
    }

    this.paginationArray = Array.from({ length: end - start }, (_, i) => i + start + 1);
    console.log(this.paginationArray + " after constructPaginationNumbers");
  }

  chatModalOpen = false;
  currentChatMessages: ChatMessage[] = [];
  currentReportId: number | null = null;

  openChatModal(detail: ReportDetail): void {
    if (!this.chatMessages[detail.id]) {
      this.loadChatMessages(detail.id, () => {
        this.showModal(detail.id);
      });
    } else {
      this.showModal(detail.id);
    }
  }

  private showModal(reportId: number) {
    this.currentReportId       = reportId;
    this.currentChatMessages   = this.chatMessages[reportId] ?? [];
    this.chatModalOpen         = true;
  }

  closeChatModal(): void {
    this.chatModalOpen       = false;
    this.currentChatMessages = [];
    this.currentReportId     = null;
  }

  /**
   * Holt die letzten 10 Nachrichten und speichert sie in chatMessages[reportId].
   * Akzeptiert optional einen Callback, der ausgeführt wird, sobald die
   * Nachrichten da sind (z. B. um danach das Modal zu öffnen).
   */
  loadChatMessages(reportId: number, cb?: () => void): void {
    this.svc.getChatMessagesForReport(reportId).subscribe({
      next: messages => {
        this.chatMessages[reportId] = messages;
        if (cb) cb();
      },
      error: err => console.error('Failed to load chat messages', err)
    });
  }
}
