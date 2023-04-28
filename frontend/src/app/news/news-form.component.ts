import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NewsDTO, NewsService } from './news.service';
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
  selector: 'app-news-form',
  templateUrl: './news-form.component.html',
  styleUrls: ['./news.component.scss']
})
export class NewsFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() news: NewsDTO | null = null;

  companies: any[] = [];
  clients: any[] = [];
  clientsAux: Client[] = [];

  constructor(
    private newsService: NewsService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    private clientService: ClientService,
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
      title: [null, [Validators.required]],
      description: [null, [Validators.required]],
      image: [null, []],
      clients: [[]],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      title: [this.news?.title, [Validators.required]],
      description: [this.news?.description, [Validators.required]],
      image: [this.news?.image, []],
      clients: [this.news?.clients, []],
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.news === null;
  }

  get successMessage() {
    return this.isCreating ? 'Usuário criado com sucesso' : 'Usuário atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['news']);
  }

  doSubmit() {

    const params = {
      ...this.form.value,
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    if (this.isCreating) {
      return this.newsService.create(params);
    } else {
      return this.newsService.update(this.news!.id, params);
    }
  }

  afterSubmitSuccess(news: NewsDTO, continuar: boolean): void {
    if (continuar) {
      this.router.navigate(['news', 'new']);
    } else {
      this.router.navigate(['news']);
    }
  }

  handlePreviousOrNext(newsId: number) {
    //this.get(newsId);
    this.router.navigate(['news']);
  }

  // handleSelectCompany() {
  //   if (this.form.get('type')?.value === 'COMPANY') {
  //     this.clients = [];

  //     if (!this.isCreating && this.form.controls.companies.value != null) {
  //       const clientsFromNews = this.news?.clients;
  //       this.filterClientsWhenSelectCompany();
  //       this.form.controls.clients.setValue(clientsFromNews);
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

  addClientsFromSelectedCompany() {
    this.form.controls.clients.setValue(this.clients.map(client => client.value));
  }

  get(newsId: number) {
    this.loading = true;
    this.newsService.get(newsId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (news) => {
          this.loading = false;
          this.news = news;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/news']);
          this.message.error(e.message);
        }
      );
  }

}
