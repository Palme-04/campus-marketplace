import { Injectable } from '@angular/core';
import {ReportStatus} from "../dtos/report-status";
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {ChatMessage} from "./chat.service";
import {Article, ArticleSearchResult} from "./article.service";

export interface ReportListEntry {
  reportedId:    number;
  reportMessage: string;
  reportCount:   number;
  status:        ReportStatus;
  violations:    string[];
  reportedArticleIds?: number[];
}

export interface ReportUpdateDto {
  reportedId:    number;
  reportMessage: string;
  status:        ReportStatus;
}

export interface ReportCreateDto {
  reportedId:    number;
  reportMessage: string;
  chatId?: number;
  violationInappropriateContent:    boolean;
  violationFraudulentActivity:    boolean;
  violationHarassmentSpam:    boolean;
  violationProhibitedItems:    boolean;
  articleId?:    number;
}

export interface ReportDetail {
  id:            number;
  reporterId:    number;
  reportMessage: string;
  status:        ReportStatus;
  createdAt:     string;
  chatId?:       number;
  violations:    string[];
  articleId?: number;

  reportedId?: number; //temporary because variable not needed anymore when search is implemented
}

export interface ReportSearchDetail {
  id:            number;
  reporterId:    number;
  reportMessage: string;
  status:        ReportStatus;
  createdAt:     string;
  chatId?:       number;
  violationInappropriateContent:    boolean;
  violationFraudulentActivity:    boolean;
  violationHarassmentSpam:    boolean;
  violationProhibitedItems:    boolean;
  articleId?: number;

  reportedId?: number; //temporary because variable not needed anymore when search is implemented
}

export interface ReportSearchResult {
  reports: ReportSearchDetail[];
  totalCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private baseUrl = environment.backendUrl + '/api/admin/reports';

  constructor(private http: HttpClient) {}

  search(
        onlyShowUnresolved: boolean,
        newestFirst: boolean,
        onlyShowIfInappropriateContent: boolean,
        onlyShowIfFraudulentActivity: boolean,
        onlyShowIfHarassment: boolean,
        onlyShowIfProhibitedItems: boolean,
        page: number,
        pageSize: number
  ): Observable<ReportSearchResult> {
    let url = `${this.baseUrl}/search?`;
      url += `onlyShowUnresolved=${onlyShowUnresolved}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `newestFirst=${newestFirst}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `onlyShowIfInappropriateContent=${onlyShowIfInappropriateContent}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `onlyShowIfFraudulentActivity=${onlyShowIfFraudulentActivity}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `onlyShowIfHarassment=${onlyShowIfHarassment}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `onlyShowIfProhibitedItems=${onlyShowIfProhibitedItems}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `page=${page}`;

      if(url[url.length - 1] !== '?') url += '&'
      url += `pageSize=${pageSize}`;


    return this.http.get<ReportSearchResult>(url);
  }


  getAllReports(): Observable<ReportListEntry[]> {
    return this.http.get<ReportListEntry[]>(this.baseUrl);
  }

  updateStatus(dto: ReportUpdateDto): Observable<ReportUpdateDto> {
    return this.http.patch<ReportUpdateDto>(this.baseUrl, dto);
  }

  updateStatusById(dto: { id: number, status: ReportStatus }): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${dto.id}`, dto);
  }

  getReportsForUser(reportedId: number): Observable<ReportDetail[]> {
    return this.http.get<ReportDetail[]>(`${this.baseUrl}/${reportedId}`);
  }

  createReport(dto: ReportCreateDto): Observable<Map<string, number>> {
    return this.http.post<Map<string, number>>(this.baseUrl, dto);
  }

  getChatMessagesForReport(reportId: number): Observable<ChatMessage[]> {
    return this.http.get<ChatMessage[]>(`${this.baseUrl}/${reportId}/chat-messages`);
  }



}
