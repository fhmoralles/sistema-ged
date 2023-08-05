import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NewsDTO, NewsService } from './news.service';

@Component({
  selector: 'app-news-edit-page',
  templateUrl: './news-edit-page.component.html'
})
export class NewsEditPageComponent extends OnDestroyMixin implements OnInit {

  news: NewsDTO;

  loading = false;

  constructor(
    private newsService: NewsService,
    private router: Router,
    private route: ActivatedRoute,
    private message: NzMessageService
  ) {
    super();
  }

  ngOnInit(): void {
    this.route.params
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        ({ id }) => this.get(id)
      );
  }

  get(newsId: number) {
    this.loading = true;
    this.newsService.get(newsId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (news) => {
          this.loading = false;
          this.news = news;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/news']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
