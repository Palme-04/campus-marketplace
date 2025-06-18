import {Component, OnInit} from '@angular/core';
import {User} from "../../../services/user.service";
import {environment} from "../../../../environments/environment";
import {AdminService} from "../../../services/admin.service";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {UserStatus} from "../../../dtos/user-status";
import {ConfirmActionDialogComponent} from "../adminConfirmDialogWindow/confirm-action-dialog.component";
import {MatDialog} from "@angular/material/dialog";
import {ToastrService} from "ngx-toastr";
import {RouterLink} from "@angular/router";

@Component({
  selector: 'app-admin-user-list',
  standalone: true,
  imports: [
    NgForOf,
    NgClass,
    NgIf,
    RouterLink
  ],
  templateUrl: './admin-user-list.component.html',
  styleUrl: './admin-user-list.component.scss'
})
export class AdminUserListComponent implements OnInit {
  users: User[] = [];
  backendUrl = environment.backendUrl;

  constructor(
    private adminService: AdminService,
    private dialog: MatDialog,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.adminService.getAllUsers().subscribe({
      next: data => this.users = data,
      error: err => console.error('Failed to load users', err)
    });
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
            const user = this.users.find(u => u.id === userId);
            if (user) {
              user.status = newStatus;
            }
            const statusText = newStatus === UserStatus.ACTIVE ? 'activated' : 'deactivated';
            this.toastr.success(`${user.username} ${statusText} successfully.`);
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

  protected readonly UserStatus = UserStatus;
}
