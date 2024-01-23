import { Injectable } from '@angular/core';
import { PaginationDTO, PaginationFilter } from '../theme/crud-table/crud-table.component';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';

export enum ClientType {
    FISICA = 'FISICA',
    JURIDICA = 'JURIDICA'
}

export interface Client {
  id: number;
  socialName: string;
  tradeName: string;
  clientType: ClientType;
  cnpjCpf: string;
  inspectionInfo: string;
  cep: string;
  address: string;
  number: string;
  neighborhood: string;
  city: string;
  state: string;
  complement: string;
  phone: string;
  cellphone: string;
  image: string;
  active: boolean;
  disallowDownload: boolean;
  subjects: number[];
}

export interface ClientCreateParams {
  socialName: string;
  tradeName: string;
  clientType: ClientType;
  cnpjCpf: string;
  inspectionInfo: string;
  cep: string;
  address: string;
  number: string;
  neighborhood: string;
  city: string;
  state: string;
  complement: string;
  phone: string;
  cellphone: string;
  image: string;
  active: boolean;
}

export interface ClientUpdateParams {
  socialName: string;
  tradeName: string;
  clientType: ClientType;
  cnpjCpf: string;
  inspectionInfo: string;
  cep: string;
  address: string;
  number: string;
  city: string;
  state: string;
  complement: string;
  phone: string;
  cellphone: string;
  image: string;
  active: boolean;
}

export interface ClientFilter extends PaginationFilter {
  search?: string;
}

export function appendUtf8JsonObject(formData: FormData, key: string, jsonObject: any) {
  formData.append(key, new Blob([JSON.stringify(jsonObject)], {
    type: 'application/json;charset=UTF-8'
  }));
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  constructor(private apiService: ApiService) { }

  public list(filters: ClientFilter = {}): Observable<Client[]> {
    return this.apiService.get<Client[]>('client', filters);
  }

  public listActive(filters: ClientFilter = {}): Observable<Client[]> {
    return this.apiService.get<Client[]>('client/active', filters);
  }

  public listPagination(filters: ClientFilter): Observable<PaginationDTO> {
    return this.apiService.get<PaginationDTO>('client/paginated', filters);
  }

  public listByCompanyId(companyId: number[]): Observable<Client[]> {
    const filter = {
      companiesId: companyId
    };

    return this.apiService.get<Client[]>('client/company', filter);
  }

  public get(clientId: number): Observable<Client> {
    return this.apiService.get<Client>(`client/${clientId}`);
  }

  public create({image, ...rest}: ClientCreateParams): Observable<Client> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (image != null) {
      formData.append('image', image);
      params = { ...params, image: 'image' };
    }

    appendUtf8JsonObject(formData, 'client', params);
    return this.apiService.post<Client>(`client`, formData);
  }

  public update(clientId: number, {image, ...rest}: ClientCreateParams): Observable<Client> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (image != null) {
      formData.append('image', image);
      params = { ...params, image: 'image' };
    }

    appendUtf8JsonObject(formData, 'client', params);
    return this.apiService.put<Client>(`client/${clientId}`, formData);
  }

  public delete(clientId: number) {
    return this.apiService.delete(`client/${clientId}`);
  }

}
