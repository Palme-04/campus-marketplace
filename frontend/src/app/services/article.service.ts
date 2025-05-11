// article.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {environment} from "../../environments/environment";

export interface ArticleCreateDto {
    title: string;
    description: string;
    price: number;
}
export interface Article {
    id: number;
    title: string;
    description: string;
    price: number;
    createdAt: string;
    status: string;
    sellerId: number;
}

const baseUri = environment.backendUrl + '/api/articles';

@Injectable({
    providedIn: 'root'
})
export class ArticleService {
    constructor(private http: HttpClient) {}

    createArticle(dto: ArticleCreateDto): Observable<{ id: number }> {
        return this.http.post<{ id: number }>(baseUri, dto);
    }

    getAllArticles(): Observable<Article[]> {
        return this.http.get<Article[]>(baseUri);
    }
}
