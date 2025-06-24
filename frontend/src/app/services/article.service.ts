// article.service.ts
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {environment} from "../../environments/environment";
import {ArticleStatus} from "../dtos/status";
import {ArticleCategory} from "../dtos/article-category";

export interface ArticleCreateDto {
  title: string;
  description: string;
  price: number;
  category: ArticleCategory;
}

export interface Article {
  id: number;
  title: string;
  description: string;
  price: number;
  createdAt: string;
  status: string;
  category: ArticleCategory;
  sellerId: number;
  imageFilenames?: string[];
}

export interface ArticleSearchResult {
  articles: Article[];
  totalCount: number;
}

export interface ArticleDetailDto {
  id: number;
  title: string;
  description: string;
  price: number;
  createdAt: string;
  status: string;
  category: ArticleCategory;
  imageFilenames: string[]
  seller: Seller;
}

export interface ArticleUpdateDto {
  id: number;
  title: string;
  description: string;
  price: number;
  status: ArticleStatus;
  category: ArticleCategory;
}

export interface Seller {
  id: number;
  username: string;
  email: string;
  role: string;
  status: string;
}

const baseUri = environment.backendUrl + '/api/articles';

@Injectable({
  providedIn: 'root'
})
export class ArticleService {
  constructor(private http: HttpClient) {
  }

  createArticle(dto: ArticleCreateDto): Observable<{ id: number }> {
    return this.http.post<{ id: number }>(baseUri, dto);
  }

  createArticleWithImages(dto: ArticleCreateDto, images: File[]): Observable<{ id: number }> {
    const formData = new FormData();
    formData.append('article', new Blob([JSON.stringify(dto)], {type: 'application/json'}));

    images.forEach((file, index) => {
      formData.append('images', file); // key stays "images" for multiple files
    });

    return this.http.post<{ id: number }>(baseUri, formData);
  }

  getAllArticles(): Observable<Article[]> {
    return this.http.get<Article[]>(baseUri);
  }

  getArticleById(id: number): Observable<ArticleDetailDto> {
    return this.http.get<ArticleDetailDto>(`${baseUri}/${id}`);
  }

  updateArticleWithImages(id: number, dto: ArticleUpdateDto, newImages: File[], deleteImages: string[]): Observable<void> {
    const formData = new FormData();
    formData.append('article', new Blob([JSON.stringify(dto)], {type: 'application/json'}));

    newImages.forEach(file => {
      formData.append('images', file);
    });

    if (deleteImages.length > 0) {
      formData.append('deleteImages', new Blob([JSON.stringify(deleteImages)], {type: 'application/json'}));
    }

    return this.http.put<void>(`${baseUri}/${id}`, formData);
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
    let url = `${baseUri}/search?`;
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

  deleteArticle(id: number): Observable<void> {
    return this.http.delete<void>(`${baseUri}/${id}`);
  }

  getAllArticlesFromUser(id:string): Observable<Article[]> {

    return this.http.get<Article[]>(`${baseUri}/user/${id}`);
  }

  getAllPurchasedArticlesFromCurrentUser(): Observable<Article[]> {
    return this.http.get<Article[]>(`${baseUri}/user/me/purchases`);
  }



}
