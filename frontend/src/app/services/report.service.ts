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
  violations:    number[];
}

export interface ReportUpdateDto {
  reportedId:    number;
  reportMessage: string;
  status:        ReportStatus;
}

export interface ReportCreateDto {
  reportedId:    number;
  reportMessage: string;
  violation1:    boolean;
  violation2:    boolean;
  violation3:    boolean;
  violation4:    boolean;
  chatId?: number;
}

export interface ReportDetail {
  id:            number;
  reporterId:    number;
  reportMessage: string;
  status:        ReportStatus;
  createdAt:     string;
  violations:    number[];
  chatId?:       number;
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
