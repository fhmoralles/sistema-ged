import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ReportAccessDTO, ReportAccessFilter, ReportAccessService } from './access.service';
import { Location } from '@angular/common';
import { AuthService } from 'src/app/auth/auth.service';
import { CheckPermissoesPageComponent } from 'src/app/shared/utils/check-permissoes-page-component.service';
import { ClientService } from 'src/app/client/client.service';
import { CategoryFilter, CategoryService } from 'src/app/category/category.service';
import { Type } from 'src/app/user/user.service';
import { format as formatDate } from 'date-fns';

import * as XLSX from 'xlsx';
import { formatIsoToBrDateTime } from 'src/app/shared/utils/date-utils';

@Component({
  selector: 'app-access-page',
  templateUrl: './access-page.component.html',
  styles: [
  ]
})
export class ReportAccessPageComponent extends CheckPermissoesPageComponent implements OnInit {

  accesses: ReportAccessDTO[] = [];
  clients: any[] = [];
  categories: any[] = [];

  period: Date[] | undefined;
  clientId: number | undefined;
  categoryId: number | undefined;

  loading = false;

  constructor(
    private reportAccessService: ReportAccessService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private clientService: ClientService,
    private categoryService: CategoryService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    //this.list();
    this.searchClients();
    this.listCategories();
  }

  searchClients() {
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          /*
          if (this.isTechnical) {
            clients = clients.filter(c => this.authService.currentUser?.clientsId?.includes(c.id));
          }
          */
          this.clients = clients.map(client => ({ label: client.socialName, value: client.id }));
        },
        () => {

        }
      );
  }

  listCategories() {
    const filters: CategoryFilter = {
      search: ""
    };

    this.loading = true;
    this.categoryService.listSelectTree(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          this.categoryService.disableCategoriesWithChildren(
            this.categories);
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  list() {

      let formatedAccessStart = undefined;
      let formatedAccessEnd = undefined;
      if (this.period) {
        formatedAccessStart = formatDate(this.period[0], 'yyyy-MM-dd');
        formatedAccessEnd = formatDate(this.period[1], 'yyyy-MM-dd');
      }
      const filters: ReportAccessFilter = {
        clientId: this.clientId,
        categoryId: this.categoryId,
        accessStart: formatedAccessStart,
        accessEnd: formatedAccessEnd
      };

      this.loading = true;
      this.reportAccessService.list(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (accesses) => {
            this.accesses = accesses;
            this.loading = false;
          },
          () => {
            this.loading = false;
          }
        );
  }

  handleExport() {

    this.loading = true;
    if (this.accesses.length === 0) {
      this.message.warning('Não é possível exportar os dados.');
      return;
    }

    const report: any[] = [];
    for (const rAccess of this.accesses) {

      const dateCreatedAtFormatted = rAccess.createdAt ? formatIsoToBrDateTime(rAccess.createdAt.toString()) : '';
      const dateNotifiedAtFormatted = rAccess.notifiedAt ? formatIsoToBrDateTime(rAccess.notifiedAt.toString()) : '';
      const dateAccessedAtFormatted = rAccess.accessedAt ? formatIsoToBrDateTime(rAccess.accessedAt.toString()) : '';
      report.push(
        {
          'Cliente': rAccess.client,
          'Documento': rAccess.document,
          'Arquivo': rAccess.fileName,
          'Criado Em': dateCreatedAtFormatted,
          'Usuário': rAccess.user,
          'Notificado Em': dateNotifiedAtFormatted,
          'Acessado Em': dateAccessedAtFormatted
        }
      );

    }

    const wb: XLSX.WorkBook = XLSX.utils.book_new();
    const ws: XLSX.WorkSheet = XLSX.utils.json_to_sheet(report);

    XLSX.utils.book_append_sheet(wb, ws, 'data');
    XLSX.writeFile(wb, 'file_accesses.xlsx');
    this.loading = false;

  }


  resetFilter() {
    this.clientId = undefined;
    this.categoryId = undefined;
    this.period = undefined;
  }

  get isTechnical() {
    return this.authService.currentUser?.type === Type.TECHNICAL;
  }

}
