import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';
import { CategoryDTO } from '../category/category.service';
import { SysFileDTO } from '../shared/services/sys-file.service';
import { Client } from '../client/client.service';
import { UserBasicDTO } from '../user/user.service';
import { HttpClient } from '@angular/common/http';
import { environment } from 'src/environments/environment';
import { DocumentFileDTO } from '../document/document.service';

export enum Type {
  DOCUMENT = 'ADMIN',
  FILE = 'CLIENT'
}

export interface DirectLinkParams {
  type?: string;
  id?: string;
  token?: string;
}

export interface DirectLinkDTO {
  type?: string;
  id?: string;
  link?: string;
}

@Injectable({
  providedIn: 'root'
})
export class DirectLinkService {

  constructor(
    private apiService: ApiService,
    private httpClient: HttpClient) 
  { }

  public generateLink(params: DirectLinkParams): Observable<DirectLinkDTO> {
    return this.apiService.post<DirectLinkDTO>(`direct-link/token-generate`, params);
  }

  public validateToken(params: DirectLinkParams): Observable<DirectLinkDTO> {
    return this.apiService.post<DirectLinkDTO>(`direct-link/token-validate`, params);
  }

  public getDocumentFile(documentId: number): Observable<DocumentFileDTO> {
    return this.apiService.get<DocumentFileDTO>(`document-file/${documentId}`);
  }

}
