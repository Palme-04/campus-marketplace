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
    this.authService.authStatus$.subscribe(isLoggedIn => {
      if (!isLoggedIn) {
        this.isAdminView = false;
        localStorage.removeItem('adminView');
      } else if (this.authService.isAdmin()) {
        let storedView = localStorage.getItem('adminView');

        if (storedView === null) {
          localStorage.setItem('adminView', 'true');
          storedView = 'true';
        }

        this.isAdminView = storedView === 'true';
      }
    });
  }

  logout() {
    this.authService.logoutUser();
    localStorage.removeItem('adminView');
    this.isAdminView = false;
  }

  toggleAdminView(isAdmin: boolean) {
    this.isAdminView = isAdmin;
    localStorage.setItem('adminView', String(isAdmin));
  }

}
