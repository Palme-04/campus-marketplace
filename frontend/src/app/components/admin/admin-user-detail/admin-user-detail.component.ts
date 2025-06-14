import {Component, OnInit} from '@angular/core';
import {User} from "../../../services/user.service";
import {AdminService} from "../../../services/admin.service";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {environment} from "../../../../environments/environment";
import {UserStatus} from "../../../dtos/user-status";
import {ConfirmActionDialogComponent} from "../adminConfirmDialogWindow/confirm-action-dialog.component";
import {ToastrService} from "ngx-toastr";
import {MatDialog} from "@angular/material/dialog";
import {Article, ArticleService} from "../../../services/article.service";
import {ReportDetail, ReportListEntry, ReportService, ReportUpdateDto} from "../../../services/report.service";
import {ReportStatus} from "../../../dtos/report-status";

@Component({
  selector: 'app-admin-user-detail',
  imports: [
    NgIf,
    NgClass,
    NgForOf,
    RouterLink,
    DatePipe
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

  constructor(
    private adminService: AdminService,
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

    const id = this.route.snapshot.paramMap.get('id')!;
    this.adminService.getUserById(id).subscribe({
      next: u => this.user = u,
      error: err => {
        console.error(err);
        this.errorMessage = 'Could not load User';
      }
    });

    this.articleService.getAllArticlesFromUser(id).subscribe({
      next: data => this.articles = data,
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
            this.toastr.error('Error changing User Account Status.', 'Error');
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
            this.errorMessage = 'Could not delete user';
            this.toastr.error('Error deleting user.');
          }
        });
      }
    });
  }

  private loadReportSummary(userId: number) {
    this.reportService.getAllReports().subscribe(list => {
      this.report = list.find(r => r.reportedId === userId);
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

  readonly ReportStatus = ReportStatus;

  protected readonly UserStatus = UserStatus;
}
