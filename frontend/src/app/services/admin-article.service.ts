import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class AdminArticleService {
  private baseUrl = `${environment.backendUrl}/api/admin/articles`;

  constructor(private http: HttpClient) { }

  deleteArticleById(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
