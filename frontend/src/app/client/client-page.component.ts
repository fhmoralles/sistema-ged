import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { Client, ClientFilter, ClientService } from './client.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';;

@Component({
  selector: 'app-client-page',
  templateUrl: './client-page.component.html',
  styles: [
  ]
})
export class ClientPageComponent extends CheckPermissoesPageComponent implements OnInit {

  clients: any[] = [];
  companies: any[] = [];

  search: string;
  companyId: number | undefined;
  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;
  loading = false;

  constructor(
    private clientService: ClientService,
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
      const filters: ClientFilter = {
        search: this.search,
        pageIndex: this.pageIndex,
        pageSize: this.pageSize
      };

      this.loading = true;
      this.clientService.listPagination(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (pagination) => {
            this.clients = pagination.rows;
            this.loading = false;
            this.pageTotal = pagination.pageTotal;
          },
          () => {
            this.loading = false;
          }
        );
  }

  create() {
    this.router.navigate(['clientes', 'new']);
  }

  edit(client: Client) {
    this.router.navigate(['clientes', client.id]);
  }

  handleRowClick(client: Client) {
    this.router.navigate(['clientes', 'view', client.id]);
  }

  deleteFn = (client: Client) => this.clientService.delete(client.id);

  formatItemFn = (client: Client) => `Cliente ${client.tradeName}`;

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
    this.companyId = undefined;
    this.list();
  }

}
