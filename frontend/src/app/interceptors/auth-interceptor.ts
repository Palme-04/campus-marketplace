import {Injectable} from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import {AuthService} from '../services/auth.service';
import {Observable} from 'rxjs';
import {Globals} from '../global/globals';
import {environment} from "../../environments/environment";

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService, private globals: Globals) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const authUri = this.globals.backendUri + '/authentication';
    const loginUri = authUri + '/login';
    const registerUri = authUri + '/register';
    const passwortResetUri = authUri + '/password-reset';
    const resetPasswordUri = authUri + '/password-reset-request';
    const isPublicGetArticles =
      req.method === 'GET' &&
      req.url.startsWith(environment.backendUrl + '/api/articles');

    const isPublicGetProfile =
      req.method === 'GET' &&
      new RegExp(`${environment.backendUrl}/api/userprofile/-?\\d+$`).test(req.url);






    // Do not intercept login / register / password reset requests
    if (req.url === loginUri || req.url === registerUri || req.url === passwortResetUri || req.url === resetPasswordUri ||
      ((isPublicGetArticles || isPublicGetProfile) && !this.authService.getToken())) {
      console.log("no interception  " + req.url)
      return next.handle(req);
    }




    const authReq = req.clone({
      headers: req.headers.set('Authorization', 'Bearer ' + this.authService.getToken())
    });

    return next.handle(authReq);
  }

}
