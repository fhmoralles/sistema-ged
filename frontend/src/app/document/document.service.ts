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

export enum Type {
  ADMIN = 'ADMIN',
  CLIENT = 'CLIENT',
  TECHNICAL = 'TECHNICAL'
}

export interface DocumentFullDTO {
  id: number;
  name: string;
  description: string;
  revision: string;
  category: CategoryDTO;
  client: Client;
  comments: Boolean;
  files: DocumentFileParams[];
  createdBy: string;
  createdAt: Date;
  updatedBy: string;
  updatedAt: Date;
  notNotifyUpload: Boolean;
  notNotifySummary: Boolean;
}

export interface DocumentBasicDTO {
  id: number;
  name: string;
  category: CategoryDTO;
  client: Client;
  createBy: string;
  updateBy: string;
}

export interface DocumentMassChangeDTO {
  id: number;
  name: string;
}

export interface DocumentFileDTO {
  id: number;
  file: SysFileDTO;
}

export interface DocumentFileClickedDTO {
  id: number;
  user: UserBasicDTO;
  clickedAt: Date;
}

export interface DocumentParams {
  name: string;
  description: string;
  revision: string;
  category: CategoryDTO;
  client: Client;
  comments: Boolean;
  sysFilesId: number[];
}

export interface DocumentMassParams {
  documentsId: number[];
  categoryId: number;
}

export interface DocumentFileParams {
  id: number;
  file: SysFileDTO;
  userClickIdList: number[];
}

export interface DocumentFilter extends PaginationFilter {
  search?: string;
  categoryId?: number;
  clientsId?: number[];
  onlyWithoutClient?: Boolean;
  dateStart?: string;
  dateEnd?: string;
  userId?: number;
}

export interface DocumentCategoryFilter {
  categoryId?: number;
  clientsId?: number[];
  onlyWithoutClient?: Boolean;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentService {

  constructor(
    private apiService: ApiService,
    private httpClient: HttpClient) 
  { }

  public list(filters: DocumentFilter = {}): Observable<DocumentBasicDTO[]> {
    return this.apiService.get<DocumentBasicDTO[]>('document', filters);
  }

  //public listForMassChange(filters: DocumentFilter = {}): Observable<DocumentMassChangeDTO[]> {
  //  return this.apiService.get<DocumentMassChangeDTO[]>('document/mass-change', filters);
  //}

  public listClient(clientId: number): Observable<DocumentBasicDTO[]> {
    return this.apiService.get<DocumentBasicDTO[]>(`document/client/${clientId}`);
  }

  public listPagination(filters: DocumentFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('document/paginated', filters);
  }
 
  public listCategory(filters: DocumentCategoryFilter): Observable<DocumentBasicDTO[]> {
    return this.apiService.get<DocumentBasicDTO[]>('document/category', filters);
  }

  public listPaginationByLoggedInUserClients(filters: DocumentFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('document/paginated-client', filters);
  }

  public get(documentId: number): Observable<DocumentFullDTO> {
    return this.apiService.get<DocumentFullDTO>(`document/${documentId}`);
  }

  public create(params: DocumentParams): Observable<DocumentFullDTO> {
    return this.apiService.post<DocumentFullDTO>(`document`, params);
  }

  public update(documentId: number, params: DocumentParams): Observable<DocumentFullDTO> {
    return this.apiService.put<DocumentFullDTO>(`document/${documentId}`, params);
  }

  public massUpdate(params: DocumentParams) {
    return this.apiService.put(`document/mass-update`, params);
  }

  public delete(documentId: number) {
    return this.apiService.delete(`document/${documentId}`);
  }

  public massDelete(documentIds: string) {
    return this.apiService.delete(`document/mass-delete/${documentIds}`);
  }

  public createClickFile(documentFileId: number) {
    return this.apiService.post(`document/click/file/${documentFileId}`);
  }

  public getClicksFile(documentFileId: number): Observable<DocumentFileClickedDTO[]> {
    return this.apiService.get<DocumentFileClickedDTO[]>(`document/file/clicked/file/${documentFileId}`);
  }

  public zipFile(documentId: number): Observable<Blob> {
    return this.httpClient.get(`${environment.apiUrl}/document/zip/${documentId}`, { responseType: 'blob' });
  }

}
