import { Injectable } from '@angular/core';
import {ReportStatus} from "../dtos/report-status";
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {ChatMessage} from "./chat.service";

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

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private baseUrl = environment.backendUrl + '/api/admin/reports';

  constructor(private http: HttpClient) {}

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
