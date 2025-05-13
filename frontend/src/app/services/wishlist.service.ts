// wishlist.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {environment} from "../../environments/environment";
import {Article} from "./article.service";


const baseUri = environment.backendUrl + '/api/wishlist';

@Injectable({
  providedIn: 'root'
})
export class WishlistService {
  constructor(private http: HttpClient) {}

  addArticleToWishlistById(articleId: number): Observable<void> {
    const url = `${baseUri}/${articleId}`;
    return this.http.post<void>(url, null);
  }

  removeArticleFromWishlistById(articleId: number): Observable<void> {
    const url = `${baseUri}/${articleId}`;
    return this.http.delete<void>(url);
  }

  getArticlesInWishlist(): Observable<Article[]> {
    return this.http.get<Article[]>(baseUri);
  }
}
