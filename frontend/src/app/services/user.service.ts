// user.service.ts
import {HttpClient} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";

export interface User {
  username: string;
  email: string;
  description: string;
  profileImageUrl: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private baseUrl = environment.backendUrl + '/api/userprofile';

  constructor(private http: HttpClient) {}

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}`, { withCredentials: true });
  }
}
