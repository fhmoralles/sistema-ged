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
import { SubjectService } from '../subject/subject.service';

@Component({
  selector: 'app-news-form',
  templateUrl: './news-form.component.html',
  styleUrls: ['./news.component.scss']
})
export class NewsFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() news: NewsDTO | null = null;

  clients: any[] = [];
  subjects: any[] = [];
  imageUrl = '';

  constructor(
    private newsService: NewsService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    private clientService: ClientService,
    protected message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private subjectService: SubjectService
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
    this.searchSubjects();
  }

  ngAfterViewInit(): void {

  }

  searchClients() {
    console.log('searchClients');
    this.clients = [];
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          this.clients = clients.map(client => ({ label: client.socialName, value: client.id }));;
        },
        () => {

        }
      );
  }

  clearClients() {
    console.log('clearClients');
    this.form.controls.clients.setValue(null);
  }

  searchSubjects() {
    console.log('searchSubjects');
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

  clearSubjects() {
    this.form.controls.subjects.setValue(null);
  }

  buildCreateForm() {
    this.form = this.fb.group({
      title: [null, [Validators.required]],
      description: [null, [Validators.required]],
      image: [null, []],
      backgroundColor: [null, []],      
      clients: [[]],
      subjects: [[]]
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      title: [this.news?.title, [Validators.required]],
      description: [this.news?.description, [Validators.required]],
      image: [this.news?.image, []],
      backgroundColor: [this.news?.backgroundColor || 'BRANCO', []],
      clients: [this.news?.clients, []],
      subjects: [this.news?.subjects, []],
    });

    //this.generateImageLink(this.news?.image);
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.news === null;
  }

  get successMessage() {
    return this.isCreating ? 'Notícia criada com sucesso' : 'Notícia atualizada com sucesso';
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
