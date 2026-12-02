import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { Type, UserFullDTO, UserService } from './user.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { passwordConfirmationValidation } from 'src/app/shared/utils/form-validators';
import { Client, ClientService } from '../client/client.service';
import { SysFileService } from '../shared/services/sys-file.service';
import { FileUploadComponent } from '../theme/file-upload/file-upload.component';
import { PasswordGeneratorService } from '../shared/utils/password-generator.service';
import { isFormInvalid } from '../shared/utils/form-utils';
import { ServiceError } from '../shared/services/api.service';
import { CategoryFilter, CategoryService } from '../category/category.service';

@Component({
  selector: 'app-user-form',
  templateUrl: './user-form.component.html',
  styleUrls: ['./user.component.scss']
})
export class UserFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() user: UserFullDTO | null = null;

  companies: any[] = [];
  clients: any[] = [];
  categories: any[] = [];
  clientsAux: Client[] = [];

  passwordVisible = false;
  passwordVisibleConfirm = false;
  passwordConfirmation: string;

  types = [
    { label: 'Admin', value: Type.ADMIN },
    { label: 'Cliente', value: Type.CLIENT },
    { label: 'Técnico', value: Type.TECHNICAL },
    { label: 'Fiscal', value: Type.FISCAL }
  ];

  menus = [
    'dashboard', 'company', 'client', 'product-type',
    'category', 'product', 'project', 'question',
    'form', 'form-result', 'form-result-preview', 'form-alert', 'expense-type', 'user',
  ];

  passwordProgressBarColor: string;

  constructor(
    private userService: UserService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    private clientService: ClientService,
    private categoryService: CategoryService,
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

    this.searchClients();
    this.listCategories();
  }

  ngAfterViewInit(): void {

  }

  searchClients() {
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          this.clientsAux = clients;
          this.clients = clients.map(client => ({ label: client.socialName, value: client.id }));
        },
        () => {

        }
      );
  }

  listCategories() {
    const filters: CategoryFilter = {
      search: "",
      type: "COLLECTION"
    };

    this.loading = true;
    this.categoryService.listSelectTree(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          this.categoryService.disableCategoriesWithChildren(
            this.categories);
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
      type: [null, [Validators.required]],
      email: [null, [Validators.required, Validators.email]],
      password: [, [Validators.required, Validators.minLength(1)]],
      passwordConfirmation: [null, [Validators.required, passwordConfirmationValidation('password')]],
      active: ['true', [Validators.required]],
      disallowDownload: ['false', [Validators.required]],
      clients: [[]],
      categories: [[]],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      name: [this.user?.name, [Validators.required]],
      type: [this.user?.type, [Validators.required]],
      email: [this.user?.email, [Validators.required, Validators.email]],
      password: [null, []],
      passwordConfirmation: [null, [passwordConfirmationValidation('password')]],
      active: [this.user?.active ? 'true' : 'false', [Validators.required]],
      disallowDownload: [this.user?.disallowDownload ? 'true' : 'false', [Validators.required]],
      lastLogin: [this.user?.lastLogin],
      clients: [this.user?.clients, []],
      categories: [this.user?.categories, []],
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.user === null;
  }

  get successMessage() {
    return this.isCreating ? 'Usuário criado com sucesso' : 'Usuário atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['user']);
  }

  submit(continuar = false) {
    if (isFormInvalid(this.form)) {
      return;
    }

    if (this.form.value.password?.length > 0 &&
      this.form.value.password?.length < 8) {
        this.message.error("A senha precisa ter no mínimo 8 caracteres.");
        return;
    }

    this.loading = true;

    this.doSubmit()
    .pipe(untilComponentDestroyed(this))
    .subscribe(
      (result) => {
        this.loading = false;
        this.afterSubmitSuccess(result, continuar);
        if (this.successMessage !== null) {
          this.message.success(this.successMessage);
        }
      },
      (e: ServiceError) => {
        this.loading = false;
        this.message.error(e.message);
        this.afterSubmitError(e);
      }
    );
  }

  doSubmit() {
    const params = {
      ...this.form.value,
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    if (this.isCreating) {
      return this.userService.create(params);
    } else {
      return this.userService.update(this.user!.id, params);
    }
  }

  afterSubmitSuccess(user: UserFullDTO, continuar: boolean): void {
    if (continuar) {
      this.get(user.id);
    } else {
      this.router.navigate(['user']);
    }
  }

  handlePreviousOrNext(userId: number) {
    this.get(userId);
    this.router.navigate(['user', userId]);
  }

  handleSelectTipo() {
    const clientType = this.form.get('type')?.value === 'CUSTOMER';

    if ((this.clients.length === 0 && clientType) || clientType) {
      this.searchClients();
    }
  }

  get typeForm(): Type | null {
    if (this.form === null) {
      return null;
    }
    return this.form.controls.type.value;
  }

  get(userId: number) {
    this.loading = true;
    this.userService.get(userId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (user) => {
          this.loading = false;
          this.user = user;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/user']);
          this.message.error(e.message);
        }
      );
  }

  insertAll() {
    this.form.controls.clients.setValue(this.clients.map(client => client.value));
  }

}
