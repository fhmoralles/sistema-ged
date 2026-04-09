import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { AuthService } from 'src/app/auth/auth.service';
import { DocumentFileClickedDTO, DocumentFileParams, DocumentFullDTO, DocumentService } from 'src/app/document/document.service';
import { StorageService } from 'src/app/shared/services/storage.service';
import { GetObjectCommand } from "@aws-sdk/client-s3";
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import { s3Client } from 'src/environments/environment';
import { DirectLinkService } from 'src/app/direct-link/direct-link.service';
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
  selector: 'app-grid-files',
  templateUrl: './grid-files.component.html',
  providers: []
})
export class GridFilesComponent implements OnInit {

  @Input() document: DocumentFullDTO;

  loading = false;
  pdfPreview = false;
  videoPreview = false;
  historyPreview = false;
  imagePreview = false;

  pdfSrc: Blob;
  videoUrl: string;
  imageUrl: string;
  documentFilePdf: DocumentFileParams;

  history: DocumentFileClickedDTO[];
  images: string[] = [];

  constructor(
    private storageService: StorageService,
    private documentService: DocumentService,
    private authService: AuthService,
    private direcLinkService: DirectLinkService,
    private message: NzMessageService
  ) {
  }

  ngOnInit(): void {
    this.updateLinkFile();
  }

  viewFile(documentFile: DocumentFileParams) {

    this.loading = true;
    this.createClickFile(documentFile.id)

    console.log(documentFile);
    if (documentFile.file.type === 'mp4' || documentFile.file.type === 'mov') {
      this.videoTempLink(documentFile.file.objectKey);
    } else if (documentFile.file.type === 'jpg' || documentFile.file.type === 'jpeg' ||
     documentFile.file.type === 'png' || documentFile.file.type === 'PNG') {
      this.imageTempLink(documentFile.file.objectKey);
    } else {
      console.log("1")
      this.storageService.getFile(documentFile.file.objectKey)
        .pipe()
        .subscribe(
          (response) => {
            const blob = new Blob([response], { type: 'application/' + documentFile.file.type });
            const url = window.URL.createObjectURL(blob);

            console.log("2")
            if (documentFile.file.type === 'pdf' ||
              documentFile.file.type === 'PDF') {
              console.log("3")
              this.documentFilePdf = documentFile;
              this.openPdfPreview(url);
            }
            this.loading = false;
          },
          (e) => {
            this.loading = false;
          });
    }
  }

  downLoadFile(documentFile: DocumentFileParams) {

    this.loading = true;
    this.createClickFile(documentFile.id)

    this.storageService.getFile(documentFile.file.objectKey)
      .pipe()
      .subscribe(
        (response) => {
          const blob = new Blob([response], { type: 'application/' + documentFile.file.type });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: documentFile.file.name + '.' + documentFile.file.type,
            href: url,
          }).click();
          this.loading = false;
        },
        (e) => {
          this.loading = false;
        });
  }

  createClickFile(documentFileId: number) {
    this.documentService.createClickFile(documentFileId)
      .pipe()
      .subscribe(
        () => {
          this.getDocument(this.document.id);
        },
        (e) => {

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
          this.updateLinkFile();
        },
        (e) => {
          this.loading = false;
        }
      );
  }

  public openPdfPreview(res: any) {
    this.pdfPreview = true;
    this.pdfSrc = res;
  }

  public closePreview() {
    this.pdfPreview = false;
  }

  public closeVideoPreview() {
    this.videoPreview = false;
  }

  public closeImagePreview() {
    this.imagePreview = false;
  }

  public openHistoryPreview(res: any) {
    this.historyPreview = true;
  }

  public closeHistoryPreview() {
    this.historyPreview = false;
  }

  downLoadPdf() {

    this.loading = true;
    this.storageService.getFile(this.documentFilePdf.file.objectKey)
      .pipe()
      .subscribe(
        (response) => {
          const blob = new Blob([response], { type: 'application/' + this.documentFilePdf.file.type });
          const url = window.URL.createObjectURL(blob);

          if (this.disallowDownload) {
            Object.assign(document.createElement('a'), {
              target: '_blank',
              href: url,
              print: this.documentFilePdf.file.name + '.' + this.documentFilePdf.file.type,
            }).click();
          } else {
            Object.assign(document.createElement('a'), {
              target: '_blank',
              download: this.documentFilePdf.file.name + '.' + this.documentFilePdf.file.type,
              href: url,
            }).click();
          }
          this.loading = false;
        },
        (e) => {
          this.loading = false;
        });
  }

  videoTempLink(keyToLink: string) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: keyToLink // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        this.videoUrl = url;
        this.loading = false;
        this.videoPreview = true;
        this.pdfPreview = false;
        this.imagePreview = false;
        return url;
      } catch (err) {
        this.loading = false;
        return '';
      }
    };

    run();
  }

  imageTempLink(keyToLink: string) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: keyToLink // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        //this.videoUrl = url;
        this.imageUrl = url;
        this.loading = false;
        this.videoPreview = false;
        this.pdfPreview = false;
        this.imagePreview = true;
        return url;
      } catch (err) {
        this.loading = false;
        return '';
      }
    };

    run();
  }

  isImage(url: any) {
    return url.indexOf('.jpg') >= 0 || url.indexOf('.png') >= 0 ||
      url.indexOf('.PNG') >= 0 || url.indexOf('.jpeg') >= 0;
  }

  isVideo(url: any) {
    return url.indexOf('.mp4') >= 0;
  }

  isPdf(url: any) {
    return url.indexOf('.pdf') >= 0 || url.indexOf('.PDF') >= 0;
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

  showHistory() {
    return this.authService.currentUser?.type === 'ADMIN'
      || this.authService.currentUser?.type === 'TECHNICAL';
  }

  documentHistory(fileId: number) {
    this.loading = true;
    this.documentService.getClicksFile(fileId)
      .pipe()
      .subscribe(
        (history) => {
          //this.getDocument(this.document.id);
          this.history = history;
          this.historyPreview = true;
          this.loading = false;
        },
        (e) => {
          this.loading = false;
        });

  }

  generateImageLink(documentFile: any) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: documentFile.file.objectKey // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        this.images[documentFile.id] = url;
        return url;
      } catch (err) {
        this.loading = false;
        return '';
      }
    };

    run();
  }

  getImageLink(documentfile: any) {
    return this.images[documentfile.id];
  }

  updateLinkFile() {
    if (this.document && this.document.files.length > 0) {
      for (var x in this.document.files) {
        this.generateImageLink(this.document.files[x]);
      }
    }
  }

  get disallowDownload() {
    return this.authService.currentUser?.disallowDownload;
  }

  gerarLinkAcesso(documentFile: DocumentFileParams) {

    this.direcLinkService.generateLink({ type: 'FILE', id: documentFile.id.toString() })
      .pipe()
      .subscribe(
        (response) => {
          console.log(response);
          navigator.clipboard.writeText(response?.link || '')
          .then(() => {
            this.message.success('Link copiado com sucesso!');
          })
          .catch((err) => {
            this.message.success('Erro ao copiar Link ' + err);
          });
               
        },
        (e) => {
          this.message.error('Não foi possível gerar o link para donwload!');
        });
  }

}
