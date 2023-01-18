import { Injectable } from '@angular/core';
import { ApiService } from './api.service';
import { Observable } from 'rxjs';

export class SysFileParams {
  name: string | null;
  filePath: string;
  imageFile: File;
}

export class SysFileDTO {
  id: number;
  name: string;
  type: String;
  objectKey: string;
}

export function appendUtf8JsonObject(formData: FormData, key: string, jsonObject: any) {
  formData.append(key, new Blob([JSON.stringify(jsonObject)], {
    type: 'application/json;charset=UTF-8'
  }));
}

@Injectable({
  providedIn: 'root'
})
export class SysFileService {

  constructor(private apiService: ApiService) { }

  public create({ imageFile, ...rest }: SysFileParams): Observable<SysFileDTO> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (imageFile != null) {
      formData.append('image', imageFile);
      params = { ...params, filePath: 'image' };
    }

    appendUtf8JsonObject(formData, 'sysfile', params);

    return this.apiService.post<SysFileDTO>(`sysfile`, formData);
  }

  public update(id: number, { imageFile, ...rest }: SysFileParams): Observable<SysFileDTO> {

    let params: any = {
      ...rest,
    };

    const formData = new FormData();

    if (imageFile != null) {
      formData.append('image', imageFile);
      params = { ...params, filePath: 'image' };
    }

    appendUtf8JsonObject(formData, 'sysfile', params);

    console.log(id);
    console.log(formData);
    return this.apiService.put<SysFileDTO>(`sysfile/${id}`, formData);
  }

}
