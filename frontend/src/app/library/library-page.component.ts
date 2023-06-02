import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service'; import { CategoryDTO, CategoryFilter, CategoryService } from '../category/category.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { DocumentFilter, DocumentFullDTO, DocumentService } from '../document/document.service';
;

@Component({
  selector: 'app-library-page',
  templateUrl: './library-page.component.html',
  styleUrls: ['./library.component.scss']
})
export class LibraryPageComponent extends CheckPermissoesPageComponent implements OnInit {

  categories: CategoryDTO[] = [];
  directoryCategories: CategoryDTO[] = [];
  categorySelected: CategoryDTO | null = null;

  documents: any[] | null = null;
  search: string;
  pageIndexDocument = 1;
  pageSizeDocument = 10;
  pageTotalDocument = 20;
  documentSelect: DocumentFullDTO | null = null;

  loading = false;
  loadingZip = false;

  constructor(
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private categoryService: CategoryService,
    private documentService: DocumentService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.listCategories();
  }

  listCategories() {
    this.loading = true;
    this.categoryService.listLibraryFirstLevel()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          this.directoryCategories = [];
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  backToInitialCategories() {
    this.categories = [];
    this.directoryCategories = [];
    this.categorySelected = null;
    this.documents = null;
    this.documentSelect = null;
    this.listCategories();
  }

  openCategory(category: CategoryDTO) {

    this.loading = true;
    this.categoryService.listLibraryChildren(category.id)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          this.categorySelected = category;
          let indexCategory = this.directoryCategories.indexOf(category);

          while (indexCategory >= 0) {
            this.directoryCategories.splice(indexCategory, 1);
            if (!this.directoryCategories[indexCategory]) {
              indexCategory = -1;
            }
          }

          this.directoryCategories.push(category);
          this.listDocuments();
        },
        () => {
          this.loading = false;
        }
      );
  }

  formatItemFnDocument = (document: DocumentFullDTO) => `Documento ${document.name}`;

  pageIndexChangeDocument(pageIndex: number) {
    this.pageIndexDocument = pageIndex;
    this.listDocuments();
  }

  pageSizeChangeDocument(pageSize: number) {
    this.pageSizeDocument = pageSize;
    this.pageIndexChangeDocument(1);
  }

  listDocuments() {
    this.documents = null;
    this.documentSelect = null;
    if (this.categorySelected) {
      const filters: DocumentFilter = {
        search: this.search,
        categoryId: this.categorySelected?.id,
        onlyWithoutClient: true,
        pageIndex: this.pageIndexDocument,
        pageSize: this.pageSizeDocument
      };

      this.loading = true;
      this.documentService.listPagination(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (pagination) => {
            if (pagination && pagination.rows.length > 0) {
              this.documents = pagination.rows;
              this.pageTotalDocument = pagination.pageTotal;
            }

            this.loading = false;
          },
          () => {
            this.loading = false;
          }
        );
    }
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

  countDocuments(documents: DocumentFullDTO[]) {
    if (documents) {
      return documents.filter(d => !d.client).length;
    } else {
      return 0;
    }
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

}
