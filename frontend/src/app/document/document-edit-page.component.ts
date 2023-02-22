import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { DocumentFullDTO, DocumentService } from './document.service';

@Component({
  selector: 'app-document-edit-page',
  templateUrl: './document-edit-page.component.html'
})
export class DocumentEditPageComponent extends OnDestroyMixin implements OnInit {

  document: DocumentFullDTO;

  loading = false;

  constructor(
    private documentService: DocumentService,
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

  get(documentId: number) {
    this.loading = true;
    this.documentService.get(documentId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (document) => {
          this.loading = false;
          this.document = document;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/document']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
