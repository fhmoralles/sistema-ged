import { Injectable } from '@angular/core';
import { ApiService } from '../../shared/services/api.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class IdentificationService {

  constructor(private apiService: ApiService) { }

  public getIdPreviousOrNext(object: string, objectId: number, goToNext: Boolean): Observable<Number> {
    return this.apiService.get<Number>(`identifierSearch/${object}/${objectId}/${goToNext}`);
  }
}
