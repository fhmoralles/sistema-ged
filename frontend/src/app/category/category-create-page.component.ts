import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryDTO, CategoryService } from './category.service';

@Component({
  selector: 'app-category-create-page',
  templateUrl: './category-create-page.component.html'
})
export class CategoryCreatePageComponent extends OnDestroyMixin implements OnInit {


  categorySelectedId: number | null = null;
  categorySelected: CategoryDTO;
  loading = false;

  constructor(
    private categoryService: CategoryService,
    private router: Router,
    private route: ActivatedRoute,
    private message: NzMessageService) {super(); }

  ngOnInit(): void {
    this.route.params
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        ({ id }) => this.categorySelectedId = id  
      );

      if (this.categorySelectedId) {
        this.get(this.categorySelectedId);
      }
  }

  get(categoryId: number) {
    this.loading = true;
    this.categoryService.get(categoryId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (category) => {
          this.loading = false;
          this.categorySelected = category;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/categorias']);
          this.message.error(e.message);
        }
      );
  }

}
