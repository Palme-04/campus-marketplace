import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';

@Component({
    selector: 'app-header',
    templateUrl: './header.component.html',
    styleUrls: ['./header.component.scss'],
    standalone: false
})
export class HeaderComponent implements OnInit {
  router: any;
  isAdminView = false;

  constructor(public authService: AuthService) { }

  ngOnInit() {
    this.isAdminView = this.authService.isLoggedIn() && this.authService.isAdmin();

    this.authService.authStatus$.subscribe(isLoggedIn => {
      if (!isLoggedIn) {
        this.isAdminView = false;
      } else if (this.authService.isAdmin()) {
        this.isAdminView = true;
      }
    });
  }

  logout() {
    this.authService.logoutUser();
    this.isAdminView = false;
  }

}
