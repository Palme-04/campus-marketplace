import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";
import {Article, ArticleSearchResult} from "./article.service";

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

  search(searchTerm: string,
         minPrice: number,
         maxPrice:number,
         categories: string[],
         page: number,
         pageSize: number,
         sortBy: string,
         sortOrder: string,
         doNotShowSold: boolean,
         sellerId: number,
         filterBySeller:boolean
  ): Observable<ArticleSearchResult> {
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
    if(page >= 0){
      if(url[url.length - 1] !== '?') url += '&'
      url += `page=${page}`;
    }
    if(pageSize) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `pageSize=${pageSize}`;
    }
    if(sortBy) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `sortBy=${sortBy}`;
    }
    if(sortOrder) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `sortOrder=${sortOrder}`;
    }
    if(doNotShowSold) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `doNotShowSold=${doNotShowSold}`;
    } else{
      if(url[url.length - 1] !== '?') url += '&'
      url += `doNotShowSold=false`;
    }
    if(sellerId) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `sellerId=${sellerId}`;
    }
    if(filterBySeller) {
      if(url[url.length - 1] !== '?') url += '&'
      url += `filterBySeller=${filterBySeller}`;
    } else{
      if(url[url.length - 1] !== '?') url += '&'
      url += `filterBySeller=false`;
    }
    return this.http.get<ArticleSearchResult>(url);
  }
}
