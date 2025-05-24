import { Injectable } from '@angular/core';
import {ReportStatus} from "../dtos/report-status";
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";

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

export interface ReportDetail {
  id:            number;
  reporterId:    number;
  reportMessage: string;
  status:        ReportStatus;
  createdAt:     string;
  violations:    number[];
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

  getReportsForUser(reportedId: number): Observable<ReportDetail[]> {
    return this.http.get<ReportDetail[]>(`${this.baseUrl}/${reportedId}`);
  }
}
