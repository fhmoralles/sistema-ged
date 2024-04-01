import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { DocumentBasicDTO, DocumentFullDTO, DocumentFilter, DocumentService, Type } from './document.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ClientService } from '../client/client.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CategoryFilter, CategorySelectTreeDTO, CategoryService, CategoryType } from '../category/category.service';
import { isFormInvalid } from '../shared/utils/form-utils';
import { format as formatDate } from 'date-fns';
import { NzModalService } from 'ng-zorro-antd/modal';

@Component({
  selector: 'app-document-page',
  templateUrl: './document-page.component.html',
  styles: [
  ]
})
export class DocumentPageComponent extends CheckPermissoesPageComponent implements OnInit {

  documents: any[] = [];

  search: string;
  clientsFilter: any[] = [];
  clientsSearch: any[] = [];
  documentType: Type;
  period: Date[] | undefined;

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

  modalDocument = false;
  documentInput: DocumentFullDTO;
  documentsToDelete: number[] = [];
  documentsAllChecked = false;

  constructor(
    private documentService: DocumentService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    protected categoryService: CategoryService,
    private fb: FormBuilder,
    private clientService: ClientService,
    private modal: NzModalService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
    this.searchClients();
  }


  listFilter() {
    this.pageIndex = 1;
    this.list();
    this.searchClients();
  }

  list() {

    this.documentsAllChecked = true;
    this.documentAllChecked();
    let dateStart = undefined;
    let dateEnd = undefined;
    console.log(this.period);
    if (this.period && this.period.length > 0) {
      dateStart = formatDate(this.period[0], 'yyyy-MM-dd');
      dateEnd = formatDate(this.period[1], 'yyyy-MM-dd');
    }

    const filters: DocumentFilter = {
      search: this.search ? this.search : '',
      pageIndex: this.pageIndex,
      pageSize: this.pageSize,
      dateStart: dateStart ? dateStart + 'T00:00:00' : undefined,
      dateEnd: dateEnd ? dateEnd + 'T00:00:00' : undefined,
    };

    //if (this.isTechnical) {
    //  filters.clientsId = this.authService.currentUser?.clientsId;
    //} else {
    console.log(this.clientsFilter);
    filters.clientsId = this.clientsFilter;
    //}

    this.loading = true;
    this.documentService.listPagination(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (pagination) => {
          console.log(pagination);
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

  openMassChange() {
    this.loading = true;
    this.formMassChange.reset();
    this.documentService.list()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (documents) => {
          this.modalMassChange = true;
          this.documentsMass = documents;
          this.documentsSelect = documents.map(d => ({ label: d.name, value: d.id }));
          this.clientSelect = null;
          this.categoryOriginSelect = [];
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
    this.listCategories();
    this.searchClients();
  }

  saveMassChange() {
    if (isFormInvalid(this.formMassChange)) {
      return;
    }

    this.documentService.massUpdate(this.formMassChange.value)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.modalMassChange = false;
          this.loading = false;
          this.list();
        },
        () => {
          this.loading = false;
        }
      );
  }

  listCategories() {
    this.loading = true;
    this.categoryService.listSelectTree({ search: "" })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categoriesSelect = categories;
          this.categoryService.
            disableCategoriesWithChildren(this.categoriesSelect);
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  get isTechnical() {
    return this.authService.currentUser?.type === Type.TECHNICAL;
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

  // filterForClient() {
  //   if (this.clientSelect) {
  //     this.documentsSelect = this.documentsMass
  //       .filter(document => document.client?.id == this.clientSelect)
  //       .map(d => ({ label: d.name, value: d.id }));
  //   } else {
  //     this.documentsSelect = this.documentsMass
  //       .map(d => ({ label: d.name, value: d.id }));
  //   }
  // }

  // addDocumentsByCategoryOrigin() {
  //     this.formMassChange.controls.documentsId.setValue(
  //       this.documentsMass
  //         .filter(document => (this.categoryOriginSelect.includes(document.category?.id)))
  //         .map(d => (d.id))
  //     );

  //     this.documentsSelect = this.documentsMass
  //       .filter(document => this.categoryOriginSelect.includes(document.category?.id) )
  //       .map(d => ({ label: d.name, value: d.id }));
  // }

  addDocumentsByFilter() {
    if (this.clientSelect || this.categoryOriginSelect.length > 0) {
      this.formMassChange.controls.documentsId.setValue(
        this.documentsMass
          .filter(document => (
            (this.categoryOriginSelect.length > 0 ? this.categoryOriginSelect.includes(document.category?.id) : true)
            && (this.clientSelect && document.client?.id !== null ?
              document.client?.id == this.clientSelect : true)))
          .map(d => (d.id))
      );
    } else {
      this.formMassChange.controls.documentsId.setValue([]);
    }

    this.documentsSelect = this.documentsMass
      .filter(document => (
        (this.categoryOriginSelect.length > 0 ? this.categoryOriginSelect.includes(document.category?.id) : true)
        && (this.clientSelect && document.client?.id !== null ?
          document.client?.id == this.clientSelect : true)))
      .map(d => ({ label: d.name, value: d.id }));
  }

  openModalDocument(data: any) {
    this.modalDocument = true;
    this.documentInput = data;
  }

  closeModalDocument() {
    this.modalDocument = false;
  }

  selectDocument(document: any) {
    if (document.selected) {
      this.documentsToDelete.push(document.id);
    } else {
      this.documentsToDelete = this.documentsToDelete.filter(id => id !== document.id);
    }
  }

  documentAllChecked() {

    this.documentsAllChecked = !this.documentsAllChecked;
    if (this.documentsAllChecked) {
      this.documents.forEach(document => { document.selected = true; this.selectDocument(document); });
    } else {
      this.documents.forEach(document => { document.selected = false; this.selectDocument(document); });
    }
  }

  deleteAllChecked() {
    this.modal.confirm({
      nzTitle: 'Remover registros',
      nzContent: `
        <strong>Atenção</strong>: Tem certeza que deseja excluir os itens selecionados?
        <br> <strong>Essa ação não pode ser desfeita.</strong>
        `,
      nzOnOk: () => this.doDeleteAllChecked(),
      nzOkText: 'Confirmar',
    });
  }

  doDeleteAllChecked() {

    this.documentService.massDelete(this.documentsToDelete.toString())
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.message.success('Documentos excluídos com sucesso!');
          this.list();
        },
        () => {
          this.message.error('Não foi possível excluir documentos!');
        }
      );
    
  }
}
