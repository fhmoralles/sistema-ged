import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';

export enum Type {
  ADMIN = 'ADMIN',
  CLIENT = 'CLIENT',
  TECHNICAL = 'TECHNICAL',
  FISCAL = 'FISCAL'
}

export interface UserFullDTO {
  id: number;
  name: string;
  type: Type;
  email: string;
  clients: number[];
  categories: number[];
  active: boolean;
  disallowDownload: boolean;
  contact: string;
  lastLogin: Date;
  createdBy: string;
  createdAt: Date;
  updatedBy: string;
  updatedAt: Date;
}

export interface UserBasicDTO {
  id: number;
  type: Type;
  name: string;
  active: boolean;
  disallowDownload: boolean;
}

export interface UserParams {
  type: Type;
  name: string;
  active: boolean;
  disallowDownload: boolean;
  contact: string;
}

export interface UserFilter extends PaginationFilter {
  search?: string;
  userType?: Type;
  companyId?: number;
  customerId?: number;
  clientId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apiService: ApiService) { }

  public list(filters: UserFilter = {}): Observable<UserBasicDTO[]> {
    return this.apiService.get<UserBasicDTO[]>('user', filters);
  }

  public listPagination(filters: UserFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('user/paginated', filters);
  }

  public get(userId: number): Observable<UserFullDTO> {
    return this.apiService.get<UserFullDTO>(`user/${userId}`);
  }

  public create(params: UserParams): Observable<UserFullDTO> {
    return this.apiService.post<UserFullDTO>(`user`, params);
  }

  public update(userId: number, params: UserParams): Observable<UserFullDTO> {
    return this.apiService.put<UserFullDTO>(`user/${userId}`, params);
  }

  public updateProfile(userId: number, params: UserParams): Observable<UserFullDTO> {
    return this.apiService.put<UserFullDTO>(`user/${userId}/profile`, params);
  }

  public delete(userId: number) {
    return this.apiService.delete(`user/${userId}`);
  }

}
