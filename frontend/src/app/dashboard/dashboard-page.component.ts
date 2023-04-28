import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Router } from '@angular/router';
import { Location } from '@angular/common';
import { NewsDTO, NewsService } from '../news/news.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import { s3Client } from 'src/environments/environment';
import { GetObjectCommand } from "@aws-sdk/client-s3";
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
  selector: 'app-dashboard-page',
  templateUrl: './dashboard-page.component.html',
})
export class DashboardPageComponent extends CheckPermissoesPageComponent implements OnInit {

  user: any;

  news: NewsDTO[] = [];
  images: string[] = [];

  constructor(
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    protected newService: NewsService,
    protected message: NzMessageService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.user = this.authService.currentUser;
    this.searchNews();
  }

  get welcomeMessage() {
    if (this.user == null) {
      return `Hello, User!`;
    }
    return `Hello, ${this.user.name}!`;
  }

  searchNews() {
    this.newService.listForDashboard()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (news) => {
          this.news = news;
          for (var x in this.news) {
            this.generateImageLink(news[x]);
          }
        },
        () => {

        }
      );
  }

  generateImageLink(data: any) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: data.image // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        this.images[data.id] = url;
        return url;
      } catch (err) {
        //this.loading = false;
        return '';
      }
    };
    
    run();
  }

  markRead(data: any) {

    this.newService.markRead(data.id)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.message.success('Marcada como lida!');
        },
        () => {
          this.message.error('Não foi possível marcar como lida!');
        }
      );
  }
}
