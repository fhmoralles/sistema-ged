import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NewsDTO, NewsFilter, NewsService } from './news.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ClientService } from '../client/client.service';

@Component({
  selector: 'app-news-page',
  templateUrl: './news-page.component.html',
  styles: [
  ]
})
export class NewsPageComponent extends CheckPermissoesPageComponent implements OnInit {

  newss: any[] = [];
  clients: any[] = [];

  search: string;
  clientId: number | undefined;

  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;

  loading = false;

  constructor(
    private newsService: NewsService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
  }


  list() {
      const filters: NewsFilter = {
        search: this.search,
        pageIndex: this.pageIndex,
        pageSize: this.pageSize
      };

      this.loading = true;
      this.newsService.listPagination(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (pagination) => {
            this.newss = pagination.rows;
            this.loading = false;
            this.pageTotal = pagination.pageTotal;
          },
          () => {
            this.loading = false;
          }
        );
  }

  create() {
    this.router.navigate(['news', 'new']);
  }

  edit(news: NewsDTO) {
    this.router.navigate(['news', news.id]);
  }

  deleteFn = (news: NewsDTO) => this.newsService.delete(news.id);

  formatItemFn = (news: NewsDTO) => `Título ${news.title}`;

  pageIndexChange(pageIndex: number) {
    this.pageIndex = pageIndex;
    this.list();
  }

  pageSizeChange(pageSize: number) {
    this.pageSize = pageSize;
    this.pageIndexChange(1);
  }


  resetFilter() {
    this.search = '';
    this.clientId = undefined;
    this.list();
  }

}
