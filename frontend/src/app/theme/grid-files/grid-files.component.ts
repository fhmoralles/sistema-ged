import { Component, Input, OnInit } from '@angular/core';
import { AuthService } from 'src/app/auth/auth.service';
import { DocumentFileParams, DocumentFullDTO, DocumentService } from 'src/app/document/document.service';
import { StorageService } from 'src/app/shared/services/storage.service';

@Component({
  selector: 'app-grid-files',
  templateUrl: './grid-files.component.html',
  providers: []
})
export class GridFilesComponent implements OnInit {

  @Input() document: DocumentFullDTO;

  loading = false;

  constructor(
    private storageService: StorageService,
    private documentService: DocumentService,
    private authService: AuthService
  ) {
  }

  ngOnInit(): void {
  }

  downLoadFile(documentFile: DocumentFileParams) {
    this.loading = true;
    this.storageService.getImage(documentFile.file.objectKey)
      .pipe()
      .subscribe(
        (response) => {
          console.log(response);
          const blob = new Blob([response], { type: 'application/' + documentFile.file.type });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: documentFile.file.name + '.' + documentFile.file.type,
            href: url,
          }).click();

          this.createClickFile(documentFile.id)
          this.loading = false;
        });
  }

  createClickFile(documentFileId: number) {
    this.loading = true;
    this.documentService.createClickFile(documentFileId)
      .pipe()
      .subscribe(
        () => {
          this.getDocument(this.document.id);
          this.loading = false;
        });
  }

  checkIfFileWasClicked(userClickIdList: number[]) {
    if (this.authService.currentUser) {
      return !userClickIdList.includes(this.authService.currentUser?.id)
    } else {
      return true;
    }
  }

  getDocument(documentId: number) {
    this.loading = true;
    this.documentService.get(documentId)
      .subscribe(
        (document) => {
          this.loading = false;
          this.document = document;
        },
        (e) => {
          this.loading = false;
        }
      );
  }

  isImage(url: any) {
    return url.indexOf('.jpg') >= 0 || url.indexOf('.PNG') >= 0 || url.indexOf('.jpeg') >= 0;
  }

  isVideo(url: any) {
    return url.indexOf('.mp4') >= 0;
  }

  isPdf(url: any) {
    return url.indexOf('.pdf') >= 0;
  }

  isDoc(url: any) {
    return url.indexOf('.docx') >= 0 || url.indexOf('.doc') >= 0 || url.indexOf('.odt') >= 0;
  }

  isExcel(url: any) {
    return url.indexOf('.xlsx') >= 0 || url.indexOf('.xls') >= 0;
  }

  isFile(url: any) {
    return !this.isImage(url) && !this.isPdf(url) && !this.isDoc(url) && !this.isExcel(url) && !this.isVideo(url);
  }


}
