import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {UserDetail} from "../dtos/user-detail";


@Injectable({
  providedIn: 'root'
})
export class BlocklistService {

  private baseUrl = environment.backendUrl + '/api/blocklist';

  constructor(private http: HttpClient) {}

  getBlocklistOfUser(): Observable<UserDetail[]> {
    return this.http.get<UserDetail[]>(this.baseUrl);
  }

  isUserBlocked(blockId: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/${blockId}`);
  }

  createBlockListEntry(blockId: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${blockId}`, null);
  }

  deleteBlockListEntry(blockId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${blockId}`);
  }


}
