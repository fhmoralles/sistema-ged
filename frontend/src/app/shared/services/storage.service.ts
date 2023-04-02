import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';


@Injectable({
  providedIn: 'root'
})
export class StorageService {

  constructor(private httpClient: HttpClient) {
  }

  public imageUrl(imageName: string): string {
    return `${environment.apiUrl}/s3/download/${imageName}`;
  }

  public getFile(imageName: string): Observable<Blob> {
    return this.httpClient.get(`${environment.apiUrl}/s3/download/${imageName}`, { responseType: 'blob' });
  }

  public generateTempLink(key: string): Observable<string> {
    return this.httpClient.get<string>(`${environment.apiUrl}/s3/link/${key}`);
  }

}
