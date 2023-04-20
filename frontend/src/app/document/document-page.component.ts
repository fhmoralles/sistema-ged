import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { DocumentBasicDTO, DocumentFullDTO, DocumentFilter, DocumentService, Type } from './document.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ClientService } from '../client/client.service';

@Component({
  selector: 'app-document-page',
  templateUrl: './document-page.component.html',
  styles: [
  ]
})
export class DocumentPageComponent extends CheckPermissoesPageComponent implements OnInit {

  documents: any[] = [];

  search: string;
  documentType: Type;

  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;

  loading = false;

  constructor(
    private documentService: DocumentService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService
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
      const filters: DocumentFilter = {
        search: this.search,
        pageIndex: this.pageIndex,
        pageSize: this.pageSize
      };

      this.loading = true;
      this.documentService.listPagination(filters)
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

  create() {
    this.router.navigate(['document', 'new']);
  }

  edit(document: DocumentFullDTO) {
    this.router.navigate(['document', document.id]);
  }

  deleteFn = (document: DocumentFullDTO) => this.documentService.delete(document.id);

  formatItemFn = (document: DocumentFullDTO) => `Documento ${document.name}`;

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

}
