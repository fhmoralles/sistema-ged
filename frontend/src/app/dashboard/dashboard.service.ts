import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../shared/services/api.service';

export interface ChartUserFilterDTO {
  month: number;
  year: number;
  monthName: string;
}

export interface ChartUserYearDTO {
  mes: number;
  total: number;
}

export interface ChartUserDTO {
  id: number;
  name: string;
  total: number;
}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {

  constructor(private apiService: ApiService) { }

  public getDataChatFilter(): Observable<ChartUserFilterDTO[]> {
    return this.apiService.get<ChartUserFilterDTO[]>(`dashboard/chart/filter`);
  }

  //public getDataChatUserByYear(year: number): Observable<ChartUserYearDTO[]> {
  //  return this.apiService.get<ChartUserYearDTO[]>(`dashboard/chart/user/month/by/year/${year}`);
  //}

  public getDataChatUserMonthByYear(year: number, month: number): Observable<ChartUserDTO[]> {
    return this.apiService.get<ChartUserDTO[]>(`dashboard/chart/user/by/year/${year}/month/${month}`);
  }

  public getDataChatClientMonthByYear(year: number, month: number): Observable<ChartUserDTO[]> {
    return this.apiService.get<ChartUserDTO[]>(`dashboard/chart/client/by/year/${year}/month/${month}`);
  }

  //public getDataChatNCUserMonthByYear(year: number, month: number): Observable<ChartUserDTO[]> {
  //  return this.apiService.get<ChartUserDTO[]>(`dashboard/chart/nc/user/by/year/${year}/month/${month}`);
  //}

}
