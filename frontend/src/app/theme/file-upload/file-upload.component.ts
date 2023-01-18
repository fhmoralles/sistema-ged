import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { NzUploadChangeParam, NzUploadFile, NzUploadComponent } from 'ng-zorro-antd/upload';
import { ImageUploadService } from './file-upload.service';
import { of } from 'rxjs';
import { StorageService } from 'src/app/shared/services/storage.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Component({
  selector: 'app-file-upload',
  templateUrl: './file-upload.component.html',
})
export class FileUploadComponent implements OnInit {

  @ViewChild('nzUpload')
  nzUploadComponent: NzUploadComponent;

  @Input() imageWidth: number | 100;
  @Input() imageHeight: number | 100;

  @Input() disabled = false;

  @Input() initialImageUrl: string | null = null;
  @Input() file: File | null = null;
  @Output() fileChange = new EventEmitter<File | null>();

  @Input() showButton: boolean | true = true;
  @Input() showUploadList: boolean | true = true;

  fileList: NzUploadFile[] = [];
  previewImage: string;
  previewVisible: boolean | false;
  @Input() styleSelect = false;

  constructor(private imageUploadService: ImageUploadService, private storageService: StorageService) { }

  ngOnInit(): void {
    if (this.initialImageUrl != null) {
      this.imageUploadService.getImageFromRest(this.initialImageUrl, (base64Image: string) => {
        this.fileList = [
          { uid: '-1', name: 'imagem.png', url: base64Image }
        ];
      });
    }
  }

  update(): void {
    if (this.initialImageUrl != null) {
      this.imageUploadService.getImageFromRest(this.initialImageUrl, (base64Image: string) => {
        this.fileList = [
          { uid: '-1', name: this.initialImageUrl ? this.initialImageUrl : 'imagem.png', url: base64Image }
        ];
      });
    }
  }

  beforeUpload = (file: any) => {
    this.emitFileChange(file);

    this.imageUploadService.getBase64(file, (base64Image: string) => {
    });

    return of(false);
  }

  handlePreview = async (file: NzUploadFile) => {
    if (!file.url && !file.preview) {
      file.preview = await this.getBase64(file.originFileObj!);
    }
    this.previewImage = file.url || file.preview;
    this.previewVisible = true;
  }

  handleChange(info: NzUploadChangeParam): void {
    if (info.type === 'removed') {
      this.emitFileChange(null);
    }
  }

  emitFileChangeByUrl(initialImageUrl: string) {
    this.storageService.getImage(initialImageUrl)
    .subscribe(
      (response) => {
        const type = initialImageUrl.substr(initialImageUrl.indexOf('.') + 1);
        const blob = new Blob([response], { type: 'image/' + type });
        this.fileChange.emit(new File([blob], initialImageUrl));
      });
  }

  emitFileChange(file: File | null) {
    this.fileChange.emit(file);
  }

  getBase64(file: File): Promise<string | ArrayBuffer | null> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => resolve(reader.result);
      reader.onerror = error => reject(error);
    });
  }

  createPreview(file: any) {
    if (file != null) {
      this.getBase64Preview(file, (base64Image: string) => {
        this.fileList = [
          { ...file, name: file.name, url: base64Image }
        ];
      });
    }
  }

  public getBase64Preview(img: File, callback: (url: string) => void): void {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result!.toString()));
    reader.readAsDataURL(img);
  }

  removeFileList() {
    this.fileList = [];
  }

  getColor() {
    return this.disabled ? 'rgba(0, 0, 0, 0.25)' : '';
  }
}
