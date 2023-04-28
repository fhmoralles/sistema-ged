import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { SubjectDTO, SubjectService } from './subject.service';

@Component({
  selector: 'app-subject-edit-page',
  templateUrl: './subject-edit-page.component.html'
})
export class SubjectEditPageComponent extends OnDestroyMixin implements OnInit {

  subject: SubjectDTO;

  loading = false;

  constructor(
    private subjectService: SubjectService,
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

  get(subjectId: number) {
    this.loading = true;
    this.subjectService.get(subjectId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (subject) => {
          this.loading = false;
          this.subject = subject;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/subject']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
