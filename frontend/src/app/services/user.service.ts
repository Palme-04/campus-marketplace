// user.service.ts
import {HttpClient} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {catchError, map, Observable, of} from "rxjs";
import {environment} from "../../environments/environment";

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

  deleteCurrentUser(): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}`);
  }

  getStripeAccountIdOfCurrentUser(): Observable<string> {
    return this.http.get<string>(`${this.baseUrl}/stripeAccountId`, { observe: 'response' }).pipe(
      map(response => {
        if (response.status === 200) {
          return response.body!;
        } else if (response.status === 204) {
          return null;
        } else {
          throw new Error('Unexpected status: ' + response.status);
        }
      }),
      catchError(error => {
        console.error('Error fetching account ID:', error);
        return of(null);
      })
    );
  }
}
