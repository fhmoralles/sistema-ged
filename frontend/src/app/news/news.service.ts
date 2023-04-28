import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';

export interface NewsDTO {
  id: number;
  title: string;
  description: string;
  image: string;
  clients: number[];
  createdBy: string;
  createdAt: Date;
  updatedBy: string;
  updatedAt: Date;
}

export interface NewsParams {
  title: string;
  description: string;
}

export interface NewsFilter extends PaginationFilter {
  search?: string;
  clientId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class NewsService {

  constructor(private apiService: ApiService) { }

  public list(filters: NewsFilter = {}): Observable<NewsDTO[]> {
    return this.apiService.get<NewsDTO[]>('news', filters);
  }

  public listPagination(filters: NewsFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('news/paginated', filters);
  }

  public get(newsId: number): Observable<NewsDTO> {
    return this.apiService.get<NewsDTO>(`news/${newsId}`);
  }

  public create(params: NewsParams): Observable<NewsDTO> {
    return this.apiService.post<NewsDTO>(`news`, params);
  }

  public update(newsId: number, params: NewsParams): Observable<NewsDTO> {
    return this.apiService.put<NewsDTO>(`news/${newsId}`, params);
  }

  public delete(newsId: number) {
    return this.apiService.delete(`news/${newsId}`);
  }

}
