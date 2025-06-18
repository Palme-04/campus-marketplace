import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";
import {Article} from "./article.service";

@Injectable({
  providedIn: 'root'
})
export class AdminArticleService {
  private baseUrl = `${environment.backendUrl}/api/admin/articles`;

  constructor(private http: HttpClient) { }

  getAllArticles(): Observable<Article[]> {
    return this.http.get<Article[]>(this.baseUrl);
  }

  deleteArticleById(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  search(searchTerm: string, minPrice: number, maxPrice:number, categories: string[]): Observable<Article[]> {
    let url = `${this.baseUrl}/search?`;
    if(searchTerm) {
      url += `searchTerm=${searchTerm}`;
    }
    if(minPrice) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `minPrice=${minPrice}`;
    }
    if(maxPrice) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `maxPrice=${maxPrice}`;
    }
    for (let i = 0; i < categories.length; i++) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `categories=${categories[i]}`;
    }
    return this.http.get<Article[]>(url);
  }
}
