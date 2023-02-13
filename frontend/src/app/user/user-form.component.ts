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

@Component({
  selector: 'app-user-form',
  templateUrl: './user-form.component.html',
  styleUrls: ['./user.component.scss']
})
export class UserFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() user: UserFullDTO | null = null;

  companies: any[] = [];
  clients: any[] = [];
  clientsAux: Client[] = [];

  passwordVisible = false;
  passwordVisibleConfirm = false;
  passwordConfirmation: string;

  types = [
    { label: 'Admin', value: Type.ADMIN },
    { label: 'Cliente', value: Type.CLIENT },
    { label: 'Técnico', value: Type.TECHNICAL }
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
    protected message: NzMessageService,
    private sysFileService: SysFileService,
    private passwordGeneratorService: PasswordGeneratorService,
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

  buildCreateForm() {
    this.form = this.fb.group({
      name: [null, [Validators.required]],
      type: [null, [Validators.required]],
      email: [null, [Validators.required, Validators.email]],
      password: [, [Validators.required, Validators.minLength(8)]],
      passwordConfirmation: [null, [Validators.required, passwordConfirmationValidation('password')]],
      active: ['true', [Validators.required]],
      clients: [[]],
      clientId: [null, []],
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
      lastLogin: [this.user?.lastLogin],
      clients: [this.user?.clients, []],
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
    this.router.navigate(['usuarios']);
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
      // this.router.navigate(['usuarios', user.id]);
      // new Promise(resolve => setTimeout(resolve, 500)).then(() => window.location.reload());
      this.get(user.id);
    } else {
      this.router.navigate(['usuarios']);
    }
  }

  handlePreviousOrNext(userId: number) {
    this.get(userId);
    this.router.navigate(['usuarios', userId]);
  }

  // handleSelectCompany() {
  //   if (this.form.get('type')?.value === 'COMPANY') {
  //     this.clients = [];

  //     if (!this.isCreating && this.form.controls.companies.value != null) {
  //       const clientsFromUser = this.user?.clients;
  //       this.filterClientsWhenSelectCompany();
  //       this.form.controls.clients.setValue(clientsFromUser);
  //     }
  //   }
  // }

  handleSelectTipo() {
    //  this.handleSelectCompany();
    const clientType = this.form.get('type')?.value === 'CUSTOMER';

    if ((this.clients.length === 0 && clientType) || clientType) {
      this.searchClients();
    }
  }

  // filterClientsWhenSelectCompany() {

  //   const selectedCompanyId = this.form.value.companyId;
  //   const currentClients: any[] = [];

  //   this.form.controls.clients.setValue(null);
  //   this.clients = [];

  //   this.clientsAux.forEach(client => {
  //     client.companyIdList.forEach(companyId => {
  //       if (selectedCompanyId === companyId) {
  //         if (!currentClients.includes(client)) {
  //           currentClients.push(client);
  //         }
  //       }
  //     });
  //   });

  //   this.clients = currentClients.map(client => ({ label: client.name, value: client.id }));
  // }

  addClientsFromSelectedCompany() {
    this.form.controls.clients.setValue(this.clients.map(client => client.value));
  }

  get typeForm(): Type | null {
    if (this.form === null) {
      return null;
    }
    return this.form.controls.type.value;
  }


  // getMenuLabel(menu: string) {
  //   const menusLabelFiltered = this.menusLabel.filter(menuLabel => menuLabel.value === menu);
  //   if (menusLabelFiltered.length > 0) {
  //     return menusLabelFiltered[0].label;
  //   }
  //   return menu;
  // }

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

}
