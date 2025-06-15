// user.service.ts
import {HttpClient} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {catchError, map, Observable, of} from "rxjs";
import {environment} from "../../environments/environment";
import {UserStatus} from "../dtos/user-status";

export interface User {
  id: string,
  zipCode: string;
  imagePath: string;
  city: string;
  lastName: string;
  firstName: string;
  username: string;
  email: string;
  description: string;
  profileImageUrl: string;
  status: UserStatus;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private baseUrl = environment.backendUrl + '/api/userprofile';

  constructor(private http: HttpClient) {}

  getCurrentUser(userId : string): Observable<User> {
    if (userId){
      return this.http.get<User>(`${this.baseUrl}/${userId}`);
    }
    return this.http.get<User>(`${this.baseUrl}`);
  }

  updateCurrentUser(formData:  FormData) {
    return this.http.put<User>(`${this.baseUrl}`, formData);
  }

  deleteCurrentUser(password: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/delete`, { password });
  }



  changePassword(oldPassword : string , newPassword : string): Observable<void>{
    return this.http.post<void>(`${this.baseUrl}/change-password`, { oldPassword, newPassword });
  }

}
