import { Injectable } from '@angular/core';
import { ApiService } from '../shared/services/api.service';
import { Observable } from 'rxjs';
import { PaginationFilter } from '../theme/crud-table/crud-table.component';
import { DocumentBasicDTO } from '../document/document.service';

export enum CategoryType {
  COLLECTION = 'COLLECTION',
  LIBRARY = 'LIBRARY'
}

export interface CategoryDTO {
  id: number;
  name: string;
  type: CategoryType;
  order: number;
  categoryHierarchy: CategoryDTO;
  children: CategoryDTO[];
  documents: DocumentBasicDTO[];
  directoryHierarchy: String;
}

export interface CategorySelectTreeDTO {
  key: number;
  title: string;
  order: number;
  type: CategoryType;
  disabled: Boolean;
  children: CategorySelectTreeDTO[];
  documents: DocumentBasicDTO[];
}

export interface CategoryParams {
  name: string;
  type: CategoryType;
  order: number;
  categoryHierarchyId: number;
}

export interface CategoryFilter extends PaginationFilter {
  search?: string;
  type?: string;
}

export interface CategoryLinkParams {
  documentId?: number;
  userId?: number;
}

export interface CategoryLinkDTO {
  link?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CategoryService {

  constructor(private apiService: ApiService) { }

  public list(filters: CategoryFilter = {}): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>('category', filters);
  }

  public listFirstLevel(filters: CategoryFilter = {}): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>('category/first/level', filters);
  }

  public listLibraryFirstLevel(filters: CategoryFilter = {}): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>('category/library/first/level', filters);
  }

  public listLibraryChildren(categoryId: number, filters: CategoryFilter = {}): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>(`category/library/children/${categoryId}`, filters);
  }

  public listCollectionFirstLevel(clientId: number): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>(`category/collection/first/level/${clientId}`);
  }

  public listCollectionChildren(categoryId: number, clientId: number): Observable<CategoryDTO[]> {
    return this.apiService.get<CategoryDTO[]>(`category/collection/children/${categoryId}/client/${clientId}`);
  }

  public listSelectTree(filters: CategoryFilter = {}): Observable<CategorySelectTreeDTO[]> {
    return this.apiService.get<CategorySelectTreeDTO[]>('category/select/tree', filters);
  }

  public get(categoryId: number): Observable<CategoryDTO> {
    return this.apiService.get<CategoryDTO>(`category/${categoryId}`);
  }

  public create(params: CategoryParams): Observable<CategoryDTO> {
    return this.apiService.post<CategoryDTO>(`category`, params);
  }

  public update(categoryId: number, params: CategoryParams): Observable<CategoryDTO> {
    return this.apiService.put<CategoryDTO>(`category/${categoryId}`, params);
  }

  public delete(categoryId: number) {
    return this.apiService.delete(`category/${categoryId}`);
  }

  public disableCategoriesWithChildren(categories: CategorySelectTreeDTO[]) {
    categories.forEach(category => {
      if (category?.children) {
        category.disabled = true;
        this.disableCategoriesWithChildren(category.children);
      }
    });
  }

  public generateLink(params: CategoryLinkParams): Observable<CategoryLinkDTO> {
    return this.apiService.post<CategoryLinkDTO>(`category/link-generate`, params);
  }

}
