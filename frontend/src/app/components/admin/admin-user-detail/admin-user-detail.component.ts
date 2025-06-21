import {Component, OnInit} from '@angular/core';
import {User, UserService} from "../../../services/user.service";
import {AdminService} from "../../../services/admin.service";
import {ActivatedRoute, Router, RouterLink, RouterModule} from "@angular/router";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {environment} from "../../../../environments/environment";
import {UserStatus} from "../../../dtos/user-status";
import {ConfirmActionDialogComponent} from "../adminConfirmDialogWindow/confirm-action-dialog.component";
import {ToastrService} from "ngx-toastr";
import {MatDialog} from "@angular/material/dialog";
import {Article, ArticleService} from "../../../services/article.service";
import {ReportDetail, ReportListEntry, ReportService, ReportUpdateDto} from "../../../services/report.service";
import {ReportStatus} from "../../../dtos/report-status";
import {FormsModule} from "@angular/forms";
import {ChatMessage} from "../../../services/chat.service";

@Component({
  selector: 'app-admin-user-detail',
  standalone: true,
  imports: [
    NgIf,
    NgClass,
    NgForOf,
    RouterLink,
    DatePipe,
    FormsModule,
    RouterModule
  ],
  templateUrl: './admin-user-detail.component.html',
  styleUrl: './admin-user-detail.component.scss'
})
export class AdminUserDetailComponent implements OnInit {
  user: User | null = null;
  articles: Article[] = [];
  backendUrl = environment.backendUrl;
  errorMessage = '';
  report?: ReportListEntry;
  details: ReportDetail[] = [];
  expanded = false;
  userNames: Record<number, string> = {};
  articleTitles: Record<number, string> = {};
  currentUserId: string = '';
  chatMessages: Record<number, ChatMessage[]> = {};

  constructor(
    private adminService: AdminService,
    private userService: UserService,
    private articleService: ArticleService,
    private route: ActivatedRoute,
    private router: Router,
    private dialog: MatDialog,
    private toastr: ToastrService,
    private reportService: ReportService
  ) {}

  ngOnInit(): void {
    this.adminService.getAllUsers().subscribe({
      next: users => {
        this.userNames = {};
        for (const user of users) {
          this.userNames[user.id] = user.username;
        }
      },
      error: err => console.error('Failed to load users', err)
    });

    this.userService.getCurrentUser('').subscribe({
      next: user => {
        this.currentUserId = user.id;
      },
      error: err => console.error('Failed to load current user', err)
    });

    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.loadUserData(id);
      }
    });
  }

  private loadUserData(id: string): void {
    this.adminService.getUserById(id).subscribe({
      next: u => this.user = u,
      error: err => {
        console.error(err);
        this.errorMessage = 'Could not load User';
      }
    });

    this.articleService.getAllArticlesFromUser(id).subscribe({
      next: data => {
        this.articles = data;
        this.articleTitles = {};
        for (const article of data) {
          this.articleTitles[article.id] = article.title;
        }
      },
      error: err => console.error('Failed to load articles', err)
    });

    this.loadReportSummary(parseInt(id, 10));
  }

  changeUserStatus(userId: string, newStatus: UserStatus): void {
    const action = newStatus === UserStatus.ACTIVE ? 'enable' : 'disable';

    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: `Confirm ${action} account`,
        message: `Are you sure you want to ${action} this users account?`
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.adminService.changeUserStatus(userId, newStatus).subscribe({
          next: () => {
            if (this.user && this.user.id === userId) {
              this.user.status = newStatus;
            }
            const statusText = newStatus === UserStatus.ACTIVE ? 'activated' : 'deactivated';
            this.toastr.success(`${this.user.username} ${statusText} successfully.`);
          },
          error: err => {
            console.error(`Failed to change account status for user ${userId}`, err);
            const errorMessage = err.error?.errors?.[0] ?? 'Error changing User Account Status.';
            this.toastr.error(errorMessage, 'Error');
          }
        });
      }
    });
  }

  deleteUser(): void {
    if (!this.user) return;

    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Confirm User Deletion',
        message: `Are you sure you want to delete the user "${this.user.username}"? This action cannot be undone.`,
        requireCheckbox: true
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.adminService.deleteUserById(this.user.id.toString()).subscribe({
          next: () => {
            this.router.navigate(['/admin/users']);
            this.toastr.success('User deleted successfully.');
          },
          error: err => {
            console.error('Error deleting user', err);
            const errorMessage = err.error?.errors?.[0] ?? 'Could not delete user.';
            this.toastr.error(errorMessage, 'Error');
          }
        });
      }
    });
  }

  private loadReportSummary(userId: number) {
    this.reportService.getReportsForUser(userId).subscribe(details => {
      this.details = details;
      this.expanded = false;

      const violations = new Set<string>();
      const reportedArticleIds = new Set<number>();
      let reportCount = 0;
      let status: ReportStatus = ReportStatus.RESOLVED;

      for (const d of details) {
        d.violations.forEach(v => violations.add(v));
        if (d.articleId) reportedArticleIds.add(d.articleId);
        reportCount++;
        if (d.status === ReportStatus.PENDING) {
          status = ReportStatus.PENDING;
        }
      }

      this.report = {
        reportedId: userId,
        reportMessage: '',
        reportCount,
        violations: Array.from(violations),
        reportedArticleIds: Array.from(reportedArticleIds),
        status
      };
    });
  }

  toggleDetails() {
    if (!this.expanded && this.report) {
      this.reportService.getReportsForUser(this.report.reportedId)
        .subscribe(details => this.details = details);
    }
    this.expanded = !this.expanded;
  }

  resolve() {
    if (!this.report || this.report.status !== ReportStatus.PENDING) return;
    const dto: ReportUpdateDto = {
      reportedId:    this.report.reportedId,
      reportMessage: this.report.reportMessage,
      status:        ReportStatus.RESOLVED
    };
    this.reportService.updateStatus(dto).subscribe(updated => {
      if (this.report) this.report.status = updated.status;
    });
  }

  resolveSingle(detail: ReportDetail) {
    if (detail.status !== ReportStatus.PENDING) return;
    this.reportService.updateStatusById({ id: detail.id, status: ReportStatus.RESOLVED })
      .subscribe(() => {
        detail.status = ReportStatus.RESOLVED;
      });
  }

  userRoles = [
    { label: 'User', value: 'ROLE_USER' },
    { label: 'Admin', value: 'ROLE_ADMIN' }
  ];

  changeUserRole(): void {
    if (!this.user) return;

    const dialogRef = this.dialog.open(ConfirmActionDialogComponent, {
      width: '400px',
      data: {
        title: 'Change User Role',
        message: `Select a new role for "${this.user.username}":`,
        requireCheckbox: true,
        options: this.userRoles,
        selectedOption: this.user.role
      }
    });

    dialogRef.afterClosed().subscribe((selectedRole: string | false) => {
      if (!selectedRole || selectedRole === this.user!.role) return;

      this.adminService.changeUserRole(this.user.id.toString(), selectedRole).subscribe({
        next: () => {
          this.user!.role = selectedRole;
          this.toastr.success(`User role changed to ${selectedRole}`);
        },
        error: err => {
          const errorMsg = err.error?.errors?.[0] ?? 'Could not change user role.';
          this.toastr.error(errorMsg);
        }
      });
    });
  }

  loadChatMessages(reportId: number) {
    this.reportService.getChatMessagesForReport(reportId).subscribe({
      next: (messages) => {
        this.chatMessages[reportId] = messages;
      },
      error: err => {
        console.error('Failed to load chat messages', err);
      }
    });
  }

  readonly ReportStatus = ReportStatus;

  protected readonly UserStatus = UserStatus;
}
