import { Component, OnInit } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzUploadChangeParam } from 'ng-zorro-antd/upload';

@Component({
  selector: 'app-document-upload',
  templateUrl: './document-upload.component.html',
  styles: [
  ]
})
export class DocumentUploadComponent implements OnInit {

  constructor(private msg: NzMessageService) {}

  ngOnInit(): void {
  }

  handleChange({ file, fileList }: NzUploadChangeParam): void {
  }

}
