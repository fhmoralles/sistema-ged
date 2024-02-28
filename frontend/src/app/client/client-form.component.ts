import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { Client, ClientService } from './client.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { isFormInvalid } from '../shared/utils/form-utils';
import { ServiceError } from '../shared/services/api.service';
import { AddressService } from '../address/address.service';
import { SubjectService } from '../subject/subject.service';
import { DocumentFullDTO, DocumentService } from '../document/document.service';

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

  subjects: any[] = [];

  modalDocument = false;
  documents: any[] = [];

  constructor(
    private clientService: ClientService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    message: NzMessageService,
    private addressService: AddressService,
    private subjectService: SubjectService,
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

    this.searchSubjects();    
  }

  searchSubjects() {
    this.subjectService.list({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (subjects) => {
          this.subjects = subjects.map(subject => ({ label: subject.name, value: subject.id }));
        },
        () => {

        }
      );
  }

  buildCreateForm() {
    this.form = this.fb.group({
      socialName: [null, [Validators.required]],
      tradeName: [null, [Validators.required]],
      clientType: [null, [Validators.required]],
      cnpjCpf: ['', [Validators.required]],
      inspectionInfo: ['', [Validators.required]],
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
      active: ['true', [Validators.required]],
      disallowDownload: ['false', [Validators.required]],
      subjects: [[]],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      socialName: [this.client?.socialName, [Validators.required]],
      tradeName: [this.client?.tradeName, [Validators.required]],
      clientType: [this.client?.clientType, [Validators.required]],
      cnpjCpf: [this.client?.cnpjCpf, [Validators.required]],
      inspectionInfo: [this.client?.inspectionInfo, [Validators.required]],
      cep: [this.client?.cep],
      address: [this.client?.address ],
      number: [this.client?.number],
      neighborhood: [this.client?.neighborhood],
      city: [this.client?.city],
      state: [this.client?.state],
      complement: [this.client?.complement],
      phone: [this.client?.phone],
      cellphone: [this.client?.cellphone],
      image: [null],
      active: [this.client?.active ? 'true' : 'false', [Validators.required]],
      disallowDownload: [this.client?.disallowDownload ? 'true' : 'false', [Validators.required]],
      subjects: [this.client?.subjects, []],
    });
  }

  get isCreating() {
    return this.client == null;
  }

  get successMessage() {
    return this.isCreating ? 'Cliente criado com sucesso' : 'Cliente atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['client']);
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
      this.get(client.id);
    } else {
      this.router.navigate(['client']);
    }
  }

  handlePreviousOrNext(clientId: number) {
    this.get(clientId);
    this.router.navigate(['client', clientId]);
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

        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/client']);
          this.message.error(e.message);
        }
      );
  }
  
  fileImageChange(file: File | null) {
    this.form.controls.image.setValue(file);
   // this.beforeUpload(file, 1);
  }

  openModalDocument() {
    this.modalDocument = true;
  }

  closeModalDocument() {
    this.modalDocument = false;
  }

  searchDocuments() {

    this.documentService.listClient(this.client?.id || -1)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (documents) => {
          this.documents = documents;
        },
        () => {

        }
      );
  }

  deleteFn = (document: DocumentFullDTO) => this.documentService.delete(document.id);

  formatItemFn = (document: DocumentFullDTO) => `Documento ${document.name}`;

}
