import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from 'src/app/shared/services/api.service';

export interface ReportAccessDTO {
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
