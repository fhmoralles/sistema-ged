import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';

export function appendUtf8JsonObject(formData: FormData, key: string, jsonObject: any) {
  formData.append(key, new Blob([JSON.stringify(jsonObject)], {
    type: 'application/json;charset=UTF-8'
  }));
}

export interface NewsDTO {
  id: number;
  title: string;
  description: string;
  image: string;
  backgroundColor: string;
  clients: number[];
  subjects: number[];
  createdBy: string;
  createdAt: Date;
  updatedBy: string;
  updatedAt: Date;
}

export interface NewsParams {
  title: string;
  description: string;
  image: string;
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

  public listForDashboard(): Observable<NewsDTO[]> {
    return this.apiService.get<NewsDTO[]>('news/dashboard');
  }

  public listPagination(filters: NewsFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('news/paginated', filters);
  }

  public get(newsId: number): Observable<NewsDTO> {
    return this.apiService.get<NewsDTO>(`news/${newsId}`);
  }

  public markRead(newsId: number): Observable<void> {
    return this.apiService.put<void>(`news/read/${newsId}`);
  }

  public create({image, ...rest}: NewsParams): Observable<NewsDTO> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (image != null) {
      formData.append('image', image);
      params = { ...params, image: 'image' };
    }

    appendUtf8JsonObject(formData, 'news', params);

    return this.apiService.post<NewsDTO>(`news`, formData);
  }

  public update(newsId: number, {image, ...rest}: NewsParams): Observable<NewsDTO> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (image != null) {
      formData.append('image', image);
      params = { ...params, image: 'image' };
    }

    appendUtf8JsonObject(formData, 'news', params);

    return this.apiService.put<NewsDTO>(`news/${newsId}`, formData);
  }

  public delete(newsId: number) {
    return this.apiService.delete(`news/${newsId}`);
  }

}
