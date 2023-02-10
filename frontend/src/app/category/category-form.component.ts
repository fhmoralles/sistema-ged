import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryType, CategoryDTO, CategoryService, CategoryFilter, CategorySelectTreeDTO } from './category.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Component({
  selector: 'app-category-form',
  templateUrl: './category-form.component.html',
  styleUrls: ['./category.component.scss']
})
export class CategoryFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() category: CategoryDTO | null = null;

  @Input() categorySelected: CategoryDTO | null = null;

  companies: any[] = [];
  categoriesHierarchy: CategorySelectTreeDTO[] = [];

  types = [
    { label: 'Padrão', value: CategoryType.DEFAULT },
    { label: 'Biblioteca', value: CategoryType.LIBRARY }
  ];

  constructor(
    private categoryService: CategoryService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    protected message: NzMessageService,
    private cdr: ChangeDetectorRef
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
    this.form = this.fb.group({
      name: [null, [Validators.required]],
      type: [this.categorySelected ? this.categorySelected.type : null, [Validators.required]],
      categoryHierarchyId: [this.categorySelected && !this.categorySelected.documents ? this.categorySelected.id : null, []],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      name: [this.category?.name, [Validators.required]],
      type: [{ value: this.category?.type, disabled: true }, [Validators.required]],
      categoryHierarchyId: [this.category?.categoryHierarchyId, []],
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.category === null;
  }

  get successMessage() {
    return this.isCreating ? 'Categoria criada com sucesso' : 'Categoria atualizada com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['categorias']);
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
    if (continuar) {
      // this.router.navigate(['categorias', category.id]);
      // new Promise(resolve => setTimeout(resolve, 500)).then(() => window.location.reload());
      this.get(category.id);
    } else {
      this.router.navigate(['categorias']);
    }
  }

  handlePreviousOrNext(categoryId: number) {
    this.get(categoryId);
    this.router.navigate(['categorias', categoryId]);
  }

  handleSelectTipo() {
    //  this.handleSelectCompany(); 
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
    this.form.controls.categoryHierarchyId.setValue(null);
    this.listCategoriesHierarchy();
  }

}
