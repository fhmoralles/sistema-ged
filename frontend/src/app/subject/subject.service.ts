import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';

export interface SubjectDTO {
  id: number;
  name: string;
  createdBy: string;
  createdAt: Date;
  updatedBy: string;
  updatedAt: Date;
}

export interface SubjectParams {
  name: string;
}

export interface SubjectFilter extends PaginationFilter {
  search?: string;
}

@Injectable({
  providedIn: 'root'
})
export class SubjectService {

  constructor(private apiService: ApiService) { }

  public list(filters: SubjectFilter = {}): Observable<SubjectDTO[]> {
    return this.apiService.get<SubjectDTO[]>('subject', filters);
  }

  public listPagination(filters: SubjectFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('subject/paginated', filters);
  }

  public get(subjectId: number): Observable<SubjectDTO> {
    return this.apiService.get<SubjectDTO>(`subject/${subjectId}`);
  }

  public create(params: SubjectParams): Observable<SubjectDTO> {
    return this.apiService.post<SubjectDTO>(`subject`, params);
  }

  public update(subjectId: number, params: SubjectParams): Observable<SubjectDTO> {
    return this.apiService.put<SubjectDTO>(`subject/${subjectId}`, params);
  }

  public delete(subjectId: number) {
    return this.apiService.delete(`subject/${subjectId}`);
  }

}
