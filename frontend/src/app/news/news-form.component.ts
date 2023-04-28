import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NewsDTO, NewsService } from './news.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Client, ClientService } from '../client/client.service';
import { GetObjectCommand } from "@aws-sdk/client-s3";
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import { s3Client } from 'src/environments/environment';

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

  imageUrl = '';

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
      image: [null, []],
      clients: [this.news?.clients, []],
    });

    this.generateImageLink(this.news?.image);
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
      ...this.form.value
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
    this.router.navigate(['news']);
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

  fileImageChange(file: File | null) {
    this.form.controls.image.setValue(file);
   // this.beforeUpload(file, 1);
  }

  generateImageLink(objectKey: any) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: objectKey // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        this.imageUrl = url;
        return url;
      } catch (err) {
        this.loading = false;
        return '';
      }
    };
    
    run();
  }

}
