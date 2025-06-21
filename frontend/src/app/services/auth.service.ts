import {Injectable} from '@angular/core';
import {AuthRequest} from '../dtos/auth-request';
import {BehaviorSubject, Observable} from 'rxjs';
import { HttpClient } from '@angular/common/http';
import {tap} from 'rxjs/operators';
import {jwtDecode} from 'jwt-decode';
import {Globals} from '../global/globals';
import {RegistrationRequest} from "../dtos/registration-request";
import {UserDetail} from "../dtos/user-detail";
import { Router } from '@angular/router';
import {ToastrService} from "ngx-toastr";

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private authBaseUri: string = this.globals.backendUri + '/authentication';
  private loginUri: string = this.authBaseUri + '/login';
  private registerUri: string = this.authBaseUri + '/register';
  private userId: string;
  private _authStatus = new BehaviorSubject<boolean>(this.isLoggedIn());
  authStatus$ = this._authStatus.asObservable();

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private router: Router,
    private toastr: ToastrService
  ) {}

  /**
   * Register the user account.
   *
   * @param regRequest User registration data
   */
  registrateUser(regRequest: RegistrationRequest): Observable<UserDetail> {
    return this.httpClient.post<UserDetail>(this.registerUri, regRequest);
  }

  /**
   * Login in the user. If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: AuthRequest): Observable<string> {
    return this.httpClient.post(this.loginUri, authRequest, {responseType: 'text'})
      .pipe(
        tap((authResponse: string) => {
          this.setToken(authResponse);
          this._authStatus.next(true);
        })
      );
  }


  /**
   * Check if a valid JWT token is saved in the localStorage
   */
  isLoggedIn() {
    return !!this.getToken() && (this.getTokenExpirationDate(this.getToken()).valueOf() > new Date().valueOf());
  }

  logoutUser() {
    console.log('Logout');
    localStorage.removeItem('authToken');
    this._authStatus.next(false);
    this.toastr.info('You have been logged out.', 'Goodbye 👋');
    this.router.navigate(['/']);
  }

  getToken() {
    return localStorage.getItem('authToken');
  }

  /**
   * Returns the user role based on the current token
   */
  getUserRole() {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      const authInfo: string[] = decoded.rol;
      if (authInfo.includes('ROLE_ADMIN')) {
        return 'ADMIN';
      } else if (authInfo.includes('ROLE_USER')) {
        return 'USER';
      }
    }
    return 'UNDEFINED';
  }

  isAdmin(): boolean {
    return this.getUserRole() === 'ADMIN';
  }

  private setToken(authResponse: string) {
    localStorage.setItem('authToken', authResponse);
  }

  private getTokenExpirationDate(token: string): Date {

    const decoded: any = jwtDecode(token);
    if (decoded.exp === undefined) {
      return null;
    }

    const date = new Date(0);
    date.setUTCSeconds(decoded.exp);
    return date;
  }

  getUserId(): number | null {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      if (decoded.id !== undefined && decoded.id !== null) {
        return decoded.id;
      }
    }
    return null;
  }

  getCurrentUserEmail(): string | null {
    const token = this.getToken();
    if (token) {
      const decoded: any = jwtDecode(token);
      return decoded.sub || null;
    }
    return null;
  }

  getCurrentUserId(): string | null {
    const token = this.getToken();
    if (token) {
      const decoded: any = jwtDecode(token);
      return decoded.userId || null;
    }
    return null;
  }




}
