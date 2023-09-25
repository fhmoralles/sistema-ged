import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from 'src/app/shared/services/api.service';

export interface ReportAccessDTO {
  client: number;
  document: string;
  description: string;
  fileName: string;
  createdAt: Date;
  user: string;
  notifiedAt: Date;
  accessedAt: Date;
}

export interface ReportAccessFilter {
  clientId?: number;
  categoryId?: number;
  accessStart?: string;
  accessEnd?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ReportAccessService {

  constructor(private apiService: ApiService) { }

  public list(filters: ReportAccessFilter = {}): Observable<ReportAccessDTO[]> {
    return this.apiService.get<ReportAccessDTO[]>('report/access', filters);
  }

}
