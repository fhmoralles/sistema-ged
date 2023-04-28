import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NzUploadChangeParam, NzUploadFile } from 'ng-zorro-antd/upload';
import { ApiService } from '../../shared/services/api.service';
import { of } from 'rxjs';
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
  selector: 'app-image-upload',
  templateUrl: './image-upload.component.html',
  styleUrls: []
})
export class ImageUploadComponent implements OnInit {

  @Input() imageWidth: number | 100;
  @Input() imageHeight: number | 100;
  @Input() showUploadList: boolean | true = true;
  @Input() showButton: boolean | true = true;

  @Input() initialImageUrl: string | null = null;
  @Input() file: File | null = null;
  @Output() fileChange = new EventEmitter<File | null>();

  @Input() fileList: NzUploadFile[] = [];

  @Input() fileVindo: File | null = null;
  @Input() remover: String | null = null;

  @Input() numFile: string | '';

  filename: string;
  previewImage: string;
  previewVisible: boolean | false;

  @Input() styleSelect = false;
  
  constructor(
    private apiService: ApiService,
    protected message: NzMessageService) { }

  ngOnInit(): void {
    if (this.initialImageUrl != null) {
      this.getImageFromRest(this.initialImageUrl, (base64Image: string) => {
        this.fileList = [
          { uid: '-1', name: this.filename, url: base64Image }
        ];
      });
    }

    if (this.fileVindo != null) {
      this.beforeUpload(this.fileVindo);
    }

  }

  beforeUpload = (file: any) => {
    const acceptedSize = file.size / 1024 / 1024 < 10;

    if (this.fileList.length === 0) {
      if (!acceptedSize) {
        this.message.warning('O tamanho do arquivo não deve ser superior a 10MB.');
        return false;
      }
    }

    this.emitFileChange(file);

    this.filename = file.name;

    this.getBase64(file, (base64Image: string) => {
      this.fileList = [
        { ...file, name: file.name, url: base64Image }
      ];
    });

    return of(false);
  }

  public getBase64(img: File, callback: (url: string) => void): void {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result!.toString()));
    reader.readAsDataURL(img);
  }

  handleChange(info: NzUploadChangeParam): void {
    if (info.type === 'removed') {
      this.emitFileChange(null);
    }
  }

  emitFileChange(file: File | null) {
    this.fileChange.emit(file);
  }

  private getImageFromRest(url: string, callback: (img: string) => void): void {

    const formato = this.initialImageUrl != null ? this.initialImageUrl.split('.')[this.initialImageUrl.split('.').length - 1] : '';
    let type = '';

    if (formato === 'png' || formato === 'jpeg' || formato === 'jpg') {
      type = 'image/' + url.substr(url.indexOf('.') + 1);
      this.filename = 'imagem-' + this.numFile + '.' + formato;
    } else if (formato === 'pdf') {
      type = 'application/' + url.substr(url.indexOf('.') + 1);
      this.filename = 'arquivo-' + this.numFile + '.' + formato;
    } else if (formato === 'mp4') {
      type = 'video/' + url.substr(url.indexOf('.') + 1);
      this.filename = 'vídeo-' + this.numFile + '.' + formato;
    }

    this.apiService.getImage(url)
      .subscribe((response) => {

        const blob = new Blob([response], { type: type });

        const reader = new FileReader();
        reader.addEventListener('load', () => callback(reader.result!.toString()));
        reader.readAsDataURL(blob);

      },
        (e) => {

        });

  }

  handlePreview = async (file: NzUploadFile) => {
    if (!file.url && !file.preview) {
      file.preview = await this.getBase(file.originFileObj!);
    }
    this.previewImage = file.url || file.preview;

    if (file.name) {
      this.filename = file.name;
    }

    const formato = this.filename.split('.')[this.filename.split('.').length - 1];

    if (formato === 'png' || formato === 'jpeg' || formato === 'jpg') {
      this.previewVisible = true;
    } else {
      this.downLoadFile(this.previewImage, this.filename);
    }
  }

  downLoadFile(data: any, nome: string) {

    const url = data;
    const link = document.createElement('a');
    link.href = url;
    link.download = nome;
    link.click();
  }

  getBase(file: File): Promise<string | ArrayBuffer | null> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => resolve(reader.result);
      reader.onerror = error => reject(error);
    });
  }

}
