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
import { UserService } from '../user/user.service';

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
  userFilter: number;

  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;

  loading = false;

  modalMassChange = false;
  documentsSelect: any[] = [];
  //categoriesSelect: any[] = [];
  categoriesOriginSelect: any[] = [];
  categoriesDestinySelect: any[] = [];
  formMassChange: FormGroup = this.fb.group({
    documentsId: [null, [Validators.required]],
    categoryId: [null, [Validators.required]]
  });

  clientSelect: any;
  categoryOriginSelect: any[] = [];
  clientsMass: any[] = [];
  clientsSelect: any[] = [];
  documentsMass: any[] = [];
  usersSelect: any[] = [];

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
    private modal: NzModalService,
    private userService: UserService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
    this.searchClients();
    this.searchUsers();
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
      userId: this.userFilter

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
    this.clientSelect = null;
    this.categoryOriginSelect = [];
    /*
    this.documentService.listForMassChange()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (documents) => {
          console.log(documents.length);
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
    */
    this.modalMassChange = true;   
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
          this.categoriesDestinySelect = categories;
          this.categoriesOriginSelect = categories.filter(category => this.categoryHasDocument(category));
          //console.log(this.categoriesSelect);
          this.categoryService.
            disableCategoriesWithChildren(this.categoriesDestinySelect);
          this.categoryService.
            disableCategoriesWithChildren(this.categoriesOriginSelect);
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  categoryHasDocument(category: any): boolean {
    //console.log("1");
    console.log(category);
    if (category.children && category.children.length > 0) {
      for (var y in category.children) {
        if(this.categoryHasDocument(category.children[y])) {
          return true;
        }
      }
    }

    console.log("2");
    if (category.documents && category.documents.length > 0) {    
      for (var x in category.documents) {
        var document = category.documents[x];
        var index = this.documentsMass.findIndex(doc => doc.id === document.id);
        console.log(category);
        console.log(this.documentsMass);
        console.log(index);
        if (index >= 0) {
          return true;
        };
      }
    }

    return false;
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

  searchUsers() {
    this.userService.list({ userType: Type.TECHNICAL })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          this.usersSelect = clients.map(user => ({ label: user.name, value: user.id }));
        },
        () => {

        }
      );
  }

  addDocumentsByClient() {

    this.loading = true;
    this.documentService.listClient(this.clientSelect)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (documents) => {
          console.log(documents.length);
          //this.modalMassChange = true;
          this.documentsMass = documents;
          this.documentsSelect = documents.map(d => ({ label: d.name, value: d.id }));
          //var categories: any[] = [];
          //for (var x in this.documentsMass) {
          //  categories.push(this.documentsMass[x].category);
          //}
          //this.categoriesSelect = categories;
          //this.categoryService.
          //  disableCategoriesWithChildren(this.categoriesSelect);
          //this.clientSelect = null;
          this.listCategories();
          //this.categoryOriginSelect = [];
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  addDocumentsByCategory() {

    console.log(this.documentsMass);
    if (this.categoryOriginSelect.length > 0) {
      this.formMassChange.controls.documentsId.setValue(
        this.documentsMass
          .filter(document => (
            this.categoryOriginSelect.length > 0 ? this.categoryOriginSelect.includes(document.category?.id) : true))
          .map(d => (d.id))
      );
    } else {
      this.formMassChange.controls.documentsId.setValue([]);
    }

    this.documentsSelect = this.documentsMass
      .filter(document => (
        this.categoryOriginSelect.length > 0 ? this.categoryOriginSelect.includes(document.category?.id) : true))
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
