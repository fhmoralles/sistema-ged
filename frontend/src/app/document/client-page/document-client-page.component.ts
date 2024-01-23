import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { DocumentFilter, DocumentFullDTO, DocumentService, Type } from '.././document.service';
import { CheckPermissoesPageComponent } from '../../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../../auth/auth.service';
import { ClientService } from '../../client/client.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-document-client-page',
  templateUrl: './document-client-page.component.html',
  styles: [
  ]
})
export class DocumentClientPageComponent extends CheckPermissoesPageComponent implements OnInit {

  documents: any[] = [];

  search: string;
  documentType: Type;

  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;

  loading = false;

  modalMassChange = false;
  documentsSelect: any[] = [];
  categoriesSelect: any[] = [];
  formMassChange: FormGroup = this.fb.group({
    documentsId: [null, [Validators.required]],
    categoryId: [null, [Validators.required]]
  });

  clientSelect: any;
  categoryOriginSelect: any[] = [];
  clientsMass: any[] = [];
  clientsSelect: any[] = [];
  documentsMass: any[] = [];

  documentSelect: DocumentFullDTO | null = null;
  loadingZip = false;

  constructor(
    private documentService: DocumentService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private fb: FormBuilder,
    private clientService: ClientService,
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
  }


  listFilter() {
    this.pageIndex = 1;
    this.list();
  }

  list() {
    this.documentSelect = null;
    const filters: DocumentFilter = {
      search: this.search,
      pageIndex: this.pageIndex,
      pageSize: this.pageSize
    };

    this.loading = true;
    this.documentService.listPaginationByLoggedInUserClients(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (pagination) => {
          this.documents = pagination.rows;
          this.loading = false;
          this.pageTotal = pagination.pageTotal;
        },
        () => {
          this.loading = false;
        }
      );
  }

  pageIndexChange(pageIndex: number) {
    this.pageIndex = pageIndex;
    this.list();
  }

  pageSizeChange(pageSize: number) {
    this.pageSize = pageSize;
    this.pageIndexChange(1);
  }


  resetFilter() {
    this.search = '';
    this.list();
  }

  searchClients() {
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          this.clientsMass = clients;
          this.clientsSelect = clients.map(client => ({ label: client.socialName, value: client.id }));
        },
        () => {

        }
      );
  }

  downloadAll(documentSelect: DocumentFullDTO) {
    this.loadingZip = true;
    this.documentService.zipFile(documentSelect.id)
      .pipe()
      .subscribe(
        (response) => {
          const blob = new Blob([response], { type: 'application/zip, application/octet-stream' });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: 'document_' + documentSelect.id + '.zip',
            href: url,
          }).click();
          this.loadingZip = false;

          documentSelect.files.forEach(documentFile => {
            this.createClickFile(documentFile.id);
          });
        },
        (e) => {
          this.loadingZip = false;
          this.message.error('Não foi possível gerar o arquivo para donwload!');
        });
  }

  createClickFile(documentFileId: number) {
    this.documentService.createClickFile(documentFileId)
      .pipe()
      .subscribe(
        () => {
          this.openDocument(this.documentSelect?.id || -1);
        },
        (e) => { });
  }

  openDocument(documentId: number) {
    this.loading = true;
    this.documentService.get(documentId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (document) => {
          this.loading = false;
          this.documentSelect = document;
        },
        (e) => {
          this.loading = false;
          this.message.error(e.message);
        }
      );
  }

  get disallowDownload() {
    return this.authService.currentUser?.disallowDownload;
  }
}
