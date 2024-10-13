import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UntypedFormBuilder, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { AuthService } from 'src/app/auth/auth.service';
import { DocumentFullDTO, DocumentService } from 'src/app/document/document.service';
import { StorageService } from 'src/app/shared/services/storage.service';
import { AbstractFormComponent } from 'src/app/shared/utils/abstract-form-component';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ServiceError } from 'src/app/shared/services/api.service';
import { DirectLinkDTO } from '../direct-link/direct-link.service';

@Component({
  selector: 'app-document-link-page',
  templateUrl: './document-link-page.component.html',
  styleUrls: ['./document-link-page.component.scss']
})
export class DocumentLinkPageComponent implements OnInit {

  token: string;
  isVisible: boolean = false;
  passwordVisible = false;
  documentSelect: DocumentFullDTO | null = null;
  //directLinkDTO: DirectLinkDTO | null = null;
  loading = false;
  typeSelected = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private fb: UntypedFormBuilder,
    private documentService: DocumentService,
    private storageService: StorageService,
    private message: NzMessageService,
  ) {
    
  }

  ngOnInit(): void {
    //ARQUIVO / DOCUMENTO.
    this.route.params
      .pipe()
      .subscribe(
        ({ id }) => this.getDocument(id)
      );

      this.route.params
      .pipe()
      .subscribe(
        ({ type }) => this.typeSelected = type
      );
      
  }

  get welcomeMessage() {
    if (!this.authService.currentUser) {
      return `Olá, Usuário!`;
    }
    return `Olá, ${this.authService.currentUser?.name}!`;
  }

  getDocument(id: number) {

    console.log('getDocument');
    this.documentService.get(id)
    .pipe()
    .subscribe(
      (document) => {
        this.loading = false;
        //this.isVisible = false;
        this.documentSelect = document;
      },
      (error: ServiceError) => {
        this.loading = false;
        this.message.error(error.message);
      }
    );
  }

  /*
  getFile() {

    this.directLinkService.getDocumentFile(Number(this.directLinkDTO?.id))
      .pipe()
      .subscribe(
        (documentFile) => {
          this.storageService.getFile(this.directLinkDTO?.id || '')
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
        },
        (e) => {
          this.loading = false;
        });
  }
  */
}
