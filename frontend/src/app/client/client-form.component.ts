import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { Client, ClientService } from './client.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { SysFileService } from '../shared/services/sys-file.service';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { isFormInvalid } from '../shared/utils/form-utils';
import { ServiceError } from '../shared/services/api.service';
import { AddressService } from '../address/address.service';

@Component({
  selector: 'app-client-form',
  templateUrl: './client-form.component.html',
  styleUrls: [ './client.component.scss']
})
export class ClientFormComponent extends CheckPermissoesFormComponent implements OnInit {

  @Input() client: Client | null = null;

  cepMask = '00000-000';
  tellMask = '(00) 0000-0000';
  cellMask = '(00) 00000-0000';
  states: any = this.addressService.states;

  constructor(
    private clientService: ClientService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    message: NzMessageService,
    private addressService: AddressService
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
  }

  buildCreateForm() {
    this.form = this.fb.group({
      socialName: [null, [Validators.required]],
      tradeName: [null, [Validators.required]],
      clientType: [null, [Validators.required]],
      cnpjCpf: [null, [Validators.required]],
      inspectionInfo: [null],
      cep: [null],
      address: [null],
      number: [null],
      neighborhood: [null],
      city: [null],
      state: [null],
      complement: [null],
      phone: [null],
      cellphone: [null],
      image: [null],
      active: ['true', [Validators.required]]
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      socialName: [{ value: this.client?.socialName, disabled: this.isViewing }, [Validators.required]],
      tradeName: [{ value: this.client?.tradeName, disabled: this.isViewing }, [Validators.required]],
      clientType: [{ value: this.client?.clientType, disabled: this.isViewing }, [Validators.required]],
      cnpjCpf: [{ value: this.client?.cnpjCpf, disabled: this.isViewing }, [Validators.required]],
      inspectionInfo: [{ value: this.client?.inspectionInfo, disabled: this.isViewing }],
      cep: [{ value: this.client?.cep, disabled: this.isViewing }],
      address: [{ value: this.client?.address, disabled: this.isViewing }],
      number: [{ value: this.client?.number, disabled: this.isViewing }],
      neighborhood: [{ value: this.client?.neighborhood, disabled: this.isViewing }],
      city: [{ value: this.client?.city, disabled: this.isViewing }],
      state: [{ value: this.client?.state, disabled: this.isViewing }],
      complement: [{ value: this.client?.complement, disabled: this.isViewing }],
      phone: [{ value: this.client?.phone, disabled: this.isViewing }],
      cellphone: [{ value: this.client?.cellphone, disabled: this.isViewing }],
      image: [{ value: null, disabled: this.isViewing }],
      active: [{ value: this.client?.active ? 'true' : 'false', disabled: this.isViewing }, [Validators.required]]
    });
  }

  get isCreating() {
    return this.client == null;
  }

  get isViewing() {
    return this.router.url.indexOf('view') !== -1;
  }

  get successMessage() {
    return this.isCreating ? 'Cliente criado com sucesso' : 'Cliente atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['clientes']);
  }

  submit(continuar = false) {
    if (isFormInvalid(this.form)) {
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
    if (this.isCreating) {
      return this.clientService.create(this.form.value);
    } else {
      return this.clientService.update(this.client!.id, this.form.value);
    }
  }

  afterSubmitSuccess(client: Client, continuar: boolean): void {
    if (continuar) {
      // this.router.navigate(['clientes', client.id]);
      // new Promise(resolve => setTimeout(resolve, 500)).then(() => window.location.reload());
      this.get(client.id);
    } else {
      this.router.navigate(['clientes']);
    }
  }

  handlePreviousOrNext(clientId: number) {
    this.get(clientId);
    if (this.isViewing) {
      this.router.navigate(['clientes', 'view', clientId]);
    } else {
      this.router.navigate(['clientes', clientId]);
    }
  }

  get(clientId: number) {
    this.loading = true;
    this.clientService.get(clientId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (client) => {
          this.loading = false;
          this.client = client;
          this.buildEditForm();
          if (this.isViewing) {
            for (const control of Object.values(this.form.controls)) {
              control.disable();
            }
          }
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/clientes']);
          this.message.error(e.message);
        }
      );
  }
  fileImageChange(file: File | null) {
    this.form.controls.image.setValue(file);
   // this.beforeUpload(file, 1);
  }

}
