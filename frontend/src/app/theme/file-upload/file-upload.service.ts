import { Injectable } from '@angular/core';
import { StorageService } from '../../shared/services/storage.service';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Injectable({
  providedIn: 'root'
})
export class ImageUploadService extends OnDestroyMixin {

  constructor(private storageService: StorageService) {
    super();
  }

  public getBase64(img: File, callback: (url: string) => void): void {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result!.toString()));
    reader.readAsDataURL(img);
  }

  public getImageFromRest(url: string, callback: (img: string) => void): void {
    const type = url.substr(url.indexOf('.') + 1);

    this.storageService.getImage(url)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (response) => {
          const blob = new Blob([response], { type: 'image/' + type });
          const reader = new FileReader();
          reader.addEventListener('load', () => callback(reader.result!.toString()));
          reader.readAsDataURL(blob);
        },
        () => callback(''));
    }
}
