import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { UserBasicDTO, UserFullDTO, UserFilter, UserService } from './user.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ClientService } from '../client/client.service';

@Component({
  selector: 'app-user-page',
  templateUrl: './user-page.component.html',
  styles: [
  ]
})
export class UserPageComponent extends CheckPermissoesPageComponent implements OnInit {

  users: any[] = [];
  companies: any[] = [];
  clients: any[] = [];

  search: string;
  companyId: number | undefined;
  clientId: number | undefined;

  pageIndex = 1;
  pageSize = 10;
  pageTotal = 20;

  loading = false;

  constructor(
    private userService: UserService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private clientService: ClientService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
  }


  list() {
      const filters: UserFilter = {
        search: this.search,
        pageIndex: this.pageIndex,
        pageSize: this.pageSize
      };

      this.loading = true;
      this.userService.listPagination(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (pagination) => {
            this.users = pagination.rows;
            this.loading = false;
            this.pageTotal = pagination.pageTotal;
          },
          () => {
            this.loading = false;
          }
        );
  }

  create() {
    this.router.navigate(['usuarios', 'new']);
  }

  edit(user: UserFullDTO) {
    this.router.navigate(['usuarios', user.id]);
  }

  handleRowClick(user: UserFullDTO) {
    this.router.navigate(['usuarios', 'view', user.id]);
  }

  deleteFn = (user: UserFullDTO) => this.userService.delete(user.id);

  formatItemFn = (user: UserFullDTO) => `Usuário ${user.name}`;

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
    this.clientId = undefined;
    this.list();
  }

}
