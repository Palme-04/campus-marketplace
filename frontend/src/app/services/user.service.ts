// user.service.ts
import {HttpClient} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";

export interface User {
  zipCode: string;
  imagePath: string;
  city: string;
  lastName: string;
  firstName: string;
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
    return this.http.get<User>(`${this.baseUrl}`);
  }

  updateCurrentUser(formData:  FormData) {
    return this.http.put<User>(`${this.baseUrl}`, formData);
  }
}
