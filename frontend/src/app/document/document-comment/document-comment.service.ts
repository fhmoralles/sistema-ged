import { Injectable } from '@angular/core';
import { ApiService } from '../../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationFilter } from '../../theme/crud-table/crud-table.component';
import { DocumentBasicDTO } from '../document.service';
import { UserBasicDTO } from 'src/app/user/user.service';


export interface DocumentCommentDTO {
  id: number;
  comment: string;
  document: DocumentBasicDTO;
  replyExpand: boolean;
  answersList: DocumentCommentDTO[];
  createdBy: UserBasicDTO;
  createdAt: Date;
}


export interface DocumentCommentParams {
  comment: string;
  documentId?: number;
  commentAnsweredId?: number;
}

export interface DocumentCommentFilter extends PaginationFilter {
  documentId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentCommentService {

  constructor(private apiService: ApiService) { }

  public list(filters: DocumentCommentFilter = {}): Observable<DocumentCommentDTO[]> {
    return this.apiService.get<DocumentCommentDTO[]>('document-comment', filters);
  }

  public listFirstLevel(filters: DocumentCommentFilter = {}): Observable<DocumentCommentDTO[]> {
    return this.apiService.get<DocumentCommentDTO[]>('document-comment/first/level', filters);
  }

  public get(documentId: number): Observable<DocumentCommentDTO> {
    return this.apiService.get<DocumentCommentDTO>(`document-comment/${documentId}`);
  }

  public create(params: DocumentCommentParams): Observable<DocumentCommentDTO> {
    return this.apiService.post<DocumentCommentDTO>(`document-comment`, params);
  }

  public update(documentId: number, params: DocumentCommentParams): Observable<DocumentCommentDTO> {
    return this.apiService.put<DocumentCommentDTO>(`document-comment/${documentId}`, params);
  }

  public delete(documentId: number) {
    return this.apiService.delete(`document-comment/${documentId}`);
  }

}
