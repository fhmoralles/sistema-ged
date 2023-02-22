import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { Client, ClientService } from './client.service';

@Component({
  selector: 'app-client-edit-page',
  templateUrl: './client-edit-page.component.html'
})
export class ClientEditPageComponent extends OnDestroyMixin implements OnInit {

  client: Client;

  loading = false;

  constructor(
    private clientService: ClientService,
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

  get(clientId: number) {
    this.loading = true;
    this.clientService.get(clientId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (client) => {
          this.loading = false;
          this.client = client;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/clientes']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
