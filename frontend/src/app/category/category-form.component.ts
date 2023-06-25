import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryType, CategoryDTO, CategoryService, CategoryFilter, CategorySelectTreeDTO } from './category.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { DocumentBasicDTO, DocumentCategoryFilter, DocumentFilter, DocumentFullDTO, DocumentService, Type } from '../document/document.service';
import { SysFileDTO } from '../shared/services/sys-file.service';
import { StorageService } from '../shared/services/storage.service';

@Component({
  selector: 'app-category-form',
  templateUrl: './category-form.component.html',
  styleUrls: ['./category.component.scss']
})
export class CategoryFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() category: CategoryDTO | null = null;
  categoryDad: CategoryDTO | null = null;

  @Input() categorySelected: CategoryDTO | null = null;

  companies: any[] = [];
  categoriesHierarchy: CategorySelectTreeDTO[] = [];

  types = [
    { label: 'Acervo', value: CategoryType.COLLECTION },
    { label: 'Biblioteca', value: CategoryType.LIBRARY }
  ];

  documents: DocumentBasicDTO[] | undefined = [];
  search: string;
  pageIndexDocument = 1;
  pageSizeDocument = 10;
  pageTotalDocument = 20;

  modalFilesDocument = false;
  documentSelect: DocumentFullDTO;

  constructor(
    private categoryService: CategoryService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    protected message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private documentService: DocumentService
  ) {
    super(message);
  }

  ngOnInit(): void {
    super.ngOnInit();
    if (this.isCreating) {
      this.buildCreateForm();
    } else {
      this.buildEditForm();
    }

    this.listCategoriesHierarchy();
    //if (!this.isCreating) {
    //  this.listDocuments();
    //}

    this.changeSelectBuildDirectoryHierarchy();
  }

  ngAfterViewInit(): void {

  }

  listCategoriesHierarchy() {
    const filters: CategoryFilter = {
      search: "",
      type: this.form.value.type || this.category?.type || undefined
    };

    this.loading = true;
    this.categoryService.listSelectTree(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categoriesHierarchy = categories;
          this.disableCategoriesWithDocument(this.categoriesHierarchy);
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  disableCategoriesWithDocument(categories: CategorySelectTreeDTO[]) {
    categories.forEach(category => {
      if (this.category?.id === category.key) {
        category.disabled = true;
      }

      if (category?.children) {
        if (category?.documents) {
          category.disabled = true;
        }
        this.disableCategoriesWithDocument(category.children);
      } else if (category?.documents) {
        category.disabled = true;
      }
    });
  }

  buildCreateForm() {
    this.categoryDad = null;  
    this.form = this.fb.group({
      name: [null, [Validators.required]],
      type: [this.categorySelected ? this.categorySelected.type : CategoryType.COLLECTION, [Validators.required]],
      order: [0, [Validators.required]],
      categoryHierarchyId: [this.categorySelected && !this.categorySelected.documents ? this.categorySelected.id : null, []],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      name: [this.category?.name, [Validators.required]],
      type: [{ value: this.category?.type, disabled: true }, [Validators.required]],
      order: [this.category?.order, [Validators.required]],
      categoryHierarchyId: [this.category?.categoryHierarchy?.id, []],
    });

    //
    this.documents = this.category?.documents;
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.category === null;
  }

  get successMessage() {
    return this.isCreating ? 'Categoria criada com sucesso' : 'Categoria atualizada com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['category']);
  }

  doSubmit() {

    const params = {
      ...this.form.value,
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    if (this.isCreating) {
      return this.categoryService.create(params);
    } else {
      return this.categoryService.update(this.category!.id, params);
    }
  }

  afterSubmitSuccess(category: CategoryDTO, continuar: boolean): void {
    console.log('afterSubmitSuccess');
    console.log(category);
    console.log(continuar);
    if (continuar) {
      //this.get(category.id);
      //this.router.navigate(['category', 'new']);
      //this.buildCreateForm();
      this.category = null;
      this.ngOnInit();
    } else {
      this.router.navigate(['category']);
    }
  }

  handlePreviousOrNext(categoryId: number) {
    //this.get(categoryId);
    this.router.navigate(['category', 'new']);
  }

  get(categoryId: number) {
    this.loading = true;
    this.categoryService.get(categoryId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (category) => {
          this.loading = false;
          this.category = category;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/category']);
          this.message.error(e.message);
        }
      );
  }

  changingSelectType() {
    this.categoryDad = null;
    this.form.controls.categoryHierarchyId.setValue(null);
    this.listCategoriesHierarchy();
  }

  /*
  listDocuments() {
    const filters: DocumentCategoryFilter = {
      //search: this.search,
      categoryId: this.category?.id,
      //pageIndex: this.pageIndexDocument,
      //pageSize: this.pageSizeDocument
    };

    //this.loading = true;
    this.documentService.listCategory(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (documents) => {
          this.documents = documents;
          this.loading = false;
          //this.pageTotalDocument = pagination.pageTotal;
        },
        () => {
          this.loading = false;
        }
      );
  }
  */

  formatItemFnDocument = (document: DocumentFullDTO) => `Documento ${document.name}`;

  /*
  pageIndexChangeDocument(pageIndex: number) {
    this.pageIndexDocument = pageIndex;
    this.listDocuments();
  }

  pageSizeChangeDocument(pageSize: number) {
    this.pageSizeDocument = pageSize;
    this.pageIndexChangeDocument(1);
  }
  */

  changeSelectBuildDirectoryHierarchy() {
    if (this.form.value.categoryHierarchyId) {
      this.loading = true;
      this.categoryService.get(this.form.value.categoryHierarchyId)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (categoryDad) => {
            this.loading = false;
            this.categoryDad = categoryDad;
          },
          (e) => {
            this.loading = false;
            this.router.navigate(['/category']);
            this.message.error(e.message);
          }
        );
    }
  }

  openModalFilesDocument(documentId: number) {
    this.modalFilesDocument = true;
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

  closeModalFilesDocument() {
    this.modalFilesDocument = false;
  }

}
