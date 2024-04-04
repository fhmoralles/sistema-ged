import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Router } from '@angular/router';
import { Location } from '@angular/common';
import { NewsDTO, NewsService } from '../news/news.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import { s3Client } from 'src/environments/environment';
import { GetObjectCommand } from "@aws-sdk/client-s3";
import { NzMessageService } from 'ng-zorro-antd/message';
import { DashboardService } from './dashboard.service';

import * as am4charts from '@amcharts/amcharts4/charts';
import * as am4core from '@amcharts/amcharts4/core';

@Component({
  selector: 'app-dashboard-page',
  templateUrl: './dashboard-page.component.html',
})
export class DashboardPageComponent extends CheckPermissoesPageComponent implements OnInit {

  @ViewChild('userMonthByYear', { static: false })
  chartUserMonthByYear: ElementRef;

  @ViewChild('clientMonthByYear', { static: false })
  chartClientMonthByYear: ElementRef;

  user: any;
  client: any;

  news: NewsDTO[] = [];
  images: string[] = [];

  loadingNews = false;

  usersFilterYear: any[] = [];
  usersFilterMonth: any[] = [];

  selectedMonthUsersByMonthByYear: number | undefined = undefined;
  selectedYearUsersByMonthByYear: number | undefined = undefined;

  loadingUserMonthByYear: boolean = false;
  usersMonthByYear: any;

  loadingClientMonthByYear: boolean = false;
  clientsMonthByYear: any;

  constructor(
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    protected newService: NewsService,
    protected message: NzMessageService,
    protected dashboardService: DashboardService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.user = this.authService.currentUser;
    if (this.isClient()) {
      this.searchNews();
    } else {
      this.getUsersFilters();
    }
  }

  get welcomeMessage() {
    if (this.user == null) {
      return `Olá, Usuário!`;
    }
    return `Olá, ${this.user.name}!`;
  }

  searchNews() {

    this.loadingNews = true;
    this.newService.listForDashboard()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (news) => {
          this.news = news;
          this.loadingNews = false;
          for (var x in this.news) {
            this.generateImageLink(news[x]);
          }
        },
        () => {
          this.loadingNews = false;
        }
      );
  }

  generateImageLink(data: any) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: data.image // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        this.images[data.id] = url;
        return url;
      } catch (err) {
        //this.loading = false;
        return '';
      }
    };
    
    run();
  }

  markRead(data: any) {

    this.newService.markRead(data.id)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.message.success('Marcada como lida!');
          this.searchNews();
        },
        () => {
          this.message.error('Não foi possível marcar como lida!');
        }
      );
  }

  checkIfMobile() {
    return window.outerWidth < 768;
  }

  isClient() {
    return this.authService.isClient;
  }

  /** */
  getUsersFilters() {

    this.dashboardService.getDataChatFilter()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (data) => {
          let recentYear = 0;
          let recentMonth = 0;
          for (const x in data) {
            if (data[x] && data[x].month && data[x].year) {

              if (x === '0') {
                recentYear = data[x].year;
                recentMonth = data[x].month;
              }

              const existMonth = this.usersFilterMonth.filter(option => option.value === data[x].month);
              if (existMonth && existMonth.length === 0) {
                this.usersFilterMonth.push({
                  label: (
                        data[x].month === -1 ? 'Todos' :
                        data[x].month === 1 ? 'Janeiro' :
                        data[x].month === 2 ? 'Fevereiro' :
                        data[x].month === 3 ? 'Março' :
                        data[x].month === 4 ? 'Abril' :
                        data[x].month === 5 ? 'Maio' :
                        data[x].month === 6 ? 'Junho' :
                        data[x].month === 7 ? 'Julho' :
                        data[x].month === 8 ? 'Agosto' :
                        data[x].month === 9 ? 'Setembro' :
                        data[x].month === 10 ? 'Outubro' :
                        data[x].month === 11 ? 'Novembro' :
                        'Dezembro'),
                  value: data[x].month});
              }

              const existYear = this.usersFilterYear.filter(option => option.value === data[x].year);
              if (existYear && existYear.length === 0 && data[x].year >= 0) {
                this.usersFilterYear.push({ label: data[x].year, value: data[x].year});
              }

            }

          }

          this.selectedMonthUsersByMonthByYear = recentMonth;
          this.selectedYearUsersByMonthByYear = recentYear;
          this.getUsersByMonthByYear();
          this.getClientsByMonthByYear();
        }
      );
  }

  getByMonthByYear() {
    this.getUsersByMonthByYear();
    this.getClientsByMonthByYear();
  }

  getUsersByMonthByYear() {

    if (!this.selectedYearUsersByMonthByYear || !this.selectedMonthUsersByMonthByYear) {
      return;
    }

    this.loadingUserMonthByYear = true;
    this.dashboardService.getDataChatUserMonthByYear(
      this.selectedYearUsersByMonthByYear, this.selectedMonthUsersByMonthByYear)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (data) => {
          this.usersMonthByYear = data;
          this.plotChartUsersMonthByYear();
          this.loadingUserMonthByYear = false;
        },
        () => {
          this.loadingUserMonthByYear = false;
        }
      );
  }

  plotChartUsersMonthByYear() {

    const chart = am4core.create(this.chartUserMonthByYear.nativeElement, am4charts.XYChart);

    /* Create axes */
    const categoryAxis = chart.xAxes.push(new am4charts.CategoryAxis());
    categoryAxis.dataFields.category = 'name';
    categoryAxis.renderer.minGridDistance = 0;
    categoryAxis.renderer.labels.template.rotation = -90;
    categoryAxis.renderer.labels.template.fontSize = 15;
    categoryAxis.renderer.labels.template.valign = 'top';
    categoryAxis.renderer.labels.template.textAlign = 'start';
    categoryAxis.renderer.labels.template.wrap = true;
    categoryAxis.renderer.labels.template.maxWidth = 300;
    categoryAxis.renderer.labels.template.isMeasured = false;
    categoryAxis.renderer.labels.template.y = am4core.percent(50);
    categoryAxis.renderer.labels.template.horizontalCenter = 'middle';
    categoryAxis.renderer.labels.template.verticalCenter = 'middle';

    const valueAxis1 = chart.yAxes.push(new am4charts.ValueAxis());
    valueAxis1.min = 0;

    /* Create series */
    const columnSeries = chart.series.push(new am4charts.ColumnSeries());
    columnSeries.name = 'Total';
    columnSeries.dataFields.valueY = 'total';
    columnSeries.dataFields.categoryX = 'name';
    columnSeries.yAxis = valueAxis1;

    columnSeries.columns.template.tooltipText = '[#fff font-size: 15px]Total para item {categoryX}:\n[/][#fff font-size: 15px]{valueY}[/] [#fff]{additional}[/]';
    columnSeries.columns.template.fill = am4core.color('#173302');
    columnSeries.columns.template.propertyFields.fillOpacity = 'fillOpacity';
    columnSeries.columns.template.propertyFields.stroke = 'stroke';
    columnSeries.columns.template.propertyFields.strokeWidth = 'strokeWidth';
    columnSeries.columns.template.propertyFields.strokeDasharray = 'columnDash';

    chart.data = this.usersMonthByYear;

  }

  getClientsByMonthByYear() {

    if (!this.selectedYearUsersByMonthByYear || !this.selectedMonthUsersByMonthByYear) {
      return;
    }

    this.loadingClientMonthByYear = true;
    this.dashboardService.getDataChatClientMonthByYear(
      this.selectedYearUsersByMonthByYear, this.selectedMonthUsersByMonthByYear)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (data) => {
          this.clientsMonthByYear = data;
          this.plotChartClientsMonthByYear();
          this.loadingClientMonthByYear = false;
        },
        () => {
          this.loadingClientMonthByYear = false;
        }
      );
  }

  plotChartClientsMonthByYear() {

    const chart = am4core.create(this.chartClientMonthByYear.nativeElement, am4charts.XYChart);

    /* Create axes */
    const categoryAxis = chart.xAxes.push(new am4charts.CategoryAxis());
    categoryAxis.dataFields.category = 'name';
    categoryAxis.renderer.minGridDistance = 0;
    categoryAxis.renderer.labels.template.rotation = -90;
    categoryAxis.renderer.labels.template.fontSize = 15;
    categoryAxis.renderer.labels.template.valign = 'top';
    categoryAxis.renderer.labels.template.textAlign = 'start';
    categoryAxis.renderer.labels.template.wrap = true;
    categoryAxis.renderer.labels.template.maxWidth = 300;
    categoryAxis.renderer.labels.template.isMeasured = false;
    categoryAxis.renderer.labels.template.y = am4core.percent(50);
    categoryAxis.renderer.labels.template.horizontalCenter = 'middle';
    categoryAxis.renderer.labels.template.verticalCenter = 'middle';

    const valueAxis1 = chart.yAxes.push(new am4charts.ValueAxis());
    valueAxis1.min = 0;

    /* Create series */
    const columnSeries = chart.series.push(new am4charts.ColumnSeries());
    columnSeries.name = 'Total';
    columnSeries.dataFields.valueY = 'total';
    columnSeries.dataFields.categoryX = 'name';
    columnSeries.yAxis = valueAxis1;

    columnSeries.columns.template.tooltipText = '[#fff font-size: 15px]Total para item {categoryX}:\n[/][#fff font-size: 15px]{valueY}[/] [#fff]{additional}[/]';
    columnSeries.columns.template.fill = am4core.color('#173302');
    columnSeries.columns.template.propertyFields.fillOpacity = 'fillOpacity';
    columnSeries.columns.template.propertyFields.stroke = 'stroke';
    columnSeries.columns.template.propertyFields.strokeWidth = 'strokeWidth';
    columnSeries.columns.template.propertyFields.strokeDasharray = 'columnDash';

    chart.data = this.clientsMonthByYear;

  }

  /** */

}
