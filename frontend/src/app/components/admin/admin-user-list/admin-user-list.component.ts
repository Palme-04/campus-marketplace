import {Component, OnInit} from '@angular/core';
import {User} from "../../../services/user.service";
import {environment} from "../../../../environments/environment";
import {AdminService} from "../../../services/admin.service";
import {NgForOf, NgIf} from "@angular/common";

@Component({
  selector: 'app-admin-user-list',
  standalone: true,
  imports: [
    NgForOf
  ],
  templateUrl: './admin-user-list.component.html',
  styleUrl: './admin-user-list.component.scss'
})
export class AdminUserListComponent implements OnInit {
  users: User[] = [];
  backendUrl = environment.backendUrl;

  constructor(private adminService: AdminService) {}

  ngOnInit(): void {
    this.adminService.getAllUsers().subscribe({
      next: data => this.users = data,
      error: err => console.error('Failed to load users', err)
    });
  }
}
