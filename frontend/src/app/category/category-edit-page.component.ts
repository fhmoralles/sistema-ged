import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryDTO, CategoryService } from './category.service';

@Component({
  selector: 'app-category-edit-page',
  templateUrl: './category-edit-page.component.html'
})
export class CategoryEditPageComponent extends OnDestroyMixin implements OnInit {

  category: CategoryDTO;

  loading = false;

  constructor(
    private categoryService: CategoryService,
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

  get(categoryId: number) {
    this.loading = true;
    this.categoryService.get(categoryId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (category) => {
          this.loading = false;
          this.category = category;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/categorias']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
