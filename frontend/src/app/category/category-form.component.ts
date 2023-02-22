import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryType, CategoryDTO, CategoryService, CategoryFilter } from './category.service';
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
  categoriesHierarchy: any[] = [];

  types = [
    { label: 'Default', value: CategoryType.DEFAULT },
    { label: 'Library', value: CategoryType.LIBRARY }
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
      type: this.form.value.type || undefined
    };

    this.loading = true;
    this.categoryService.list(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categoriesHierarchy = categories
          .filter(c => this.category?.id != null ? (c.id != this.category?.id) : true)
          .map(category => ({ label: category.name, value: category.id }));;
          
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
}

  buildCreateForm() {
    this.form = this.fb.group({
      name: [null, [Validators.required]],
      type: [this.categorySelected ? this.categorySelected.type : null, [Validators.required]],
      categoryHierarchyId: [this.categorySelected ? 
        (this.categorySelected.type !== CategoryType.LIBRARY ? this.categorySelected.id: null) : null, []],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      name: [{ value: this.category?.name, disabled: this.isViewing }, [Validators.required]],
      type: [{ value: this.category?.type, disabled: 'true' }, [Validators.required]],
      categoryHierarchyId: [{ value: this.category?.categoryHierarchyId, disabled: 'true' }, []],
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.category === null;
  }

  get isViewing() {
    return this.category != null && this.router.url.indexOf('view') !== -1;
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
    if (this.isViewing) {
      this.router.navigate(['categorias', 'view', categoryId]);
    } else {
      this.router.navigate(['categorias', categoryId]);
    }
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
          if (this.isViewing) {
            for (const control of Object.values(this.form.controls)) {
              control.disable();
            }
          }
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
