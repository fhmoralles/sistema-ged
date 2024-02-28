import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { AuthService } from 'src/app/auth/auth.service';
import { Notification, NotificationsService } from 'src/app/notification/notification.service';
import { ApiService, ServiceError } from 'src/app/shared/services/api.service';

@Component({
  selector: 'app-dashboard-layout',
  templateUrl: './dashboard-layout.component.html',
  styleUrls: ['./dashboard-layout.component.scss']
})
export class DashboardLayoutComponent implements OnInit {

  menuDashboard = { name: 'Mural de Avisos', link: '/dashboard', icon: 'dashboard', children: null };
  menuDashboard2 = { name: 'Resumo de Acessos', link: '/resume', icon: 'dashboard', children: null };
  menuClient = { name: 'Cliente', link: '/client', icon: 'idcard', children: null };
  menuUser = { name: 'Usuário', link: '/user', icon: 'user', children: null };
  menuCategory = { name: 'Categoria', link: '/category', icon: 'group', children: null };
  menuDocument = { name: 'Documento', link: '/document', icon: 'group', children: null };
  menuDocumentClient = { name: 'Documento', link: '/document-client', icon: 'group', children: null };
  menuLibrary = { name: 'Biblioteca', link: '/library', icon: 'book', children: null };
  menuCollection = { name: 'Acervo', link: '/collection', icon: 'book', children: null };
  menuSubject = { name: 'Assunto', link: '/subject', icon: 'book', children: null };
  menuNews = { name: 'Notícias', link: '/news', icon: 'book', children: null };
  menuReport = {
    name: 'Relatorios', link: '', icon: 'form', children: [
      { name: 'Acesso', link: '/report-access', icon: 'file-text', children: null }
    ]
  };

  isCollapsed = false;
  isAdmin = false;
  isCompany = false;
  currentUser: any | null;

  menusView: any[] = [];

  notifications: Notification[] = [];
  quantityNotifications = 0;
  isVisibleNotification = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private apiService: ApiService,
    private notificationService: NotificationsService,
    private message: NzMessageService,
    private modal: NzModalService
  ) { }

  ngOnInit(): void {
    this.menusView = this.menus;
    this.currentUser = this.authService.currentUser;

    this.menusView = this.filterMenus();

    this.apiService.notificationsUpdate.subscribe(() => {
      this.searchQuantityNotifications();
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  hasLink(menu: any) {
    return menu.link && menu.link !== '';
  }

  accountConfiguration() {
    this.router.navigate(['/user-config']);
  }


  filterMenus() {

    const menusFiltered: any[] = [];
    for (const menu of this.menusView) {

      if (this.hasLink(menu)) {
        if (this.authService.hasMenuPermission(menu.link)) {
          menusFiltered.push(menu);
        }
      } else {
        const children = [];
        for (const child of menu.children!) {
          if (this.authService.hasMenuPermission(child.link)) {
            children.push(child);
          }
        }
        if (children.length > 0) {
          menu.children = children;
          menusFiltered.push(menu);
        }
      }

    }
    return menusFiltered;
  }

  get menusToView() {
    return this.menusView;
  }

  get menus() {
    return [
      this.menuDashboard,
      this.menuDashboard2,
      this.menuClient,
      this.menuUser,
      this.menuCategory,
      this.menuDocument,
      this.menuDocumentClient,
      this.menuLibrary,
      this.menuCollection,
      this.menuSubject,
      this.menuNews,
      this.menuReport
    ];
  }

  checkIfMobile() {
    return window.outerWidth < 768;
  }

  searchQuantityNotifications() {
    this.notificationService.list().subscribe(
      (quantityNotifications) => {
        this.quantityNotifications = quantityNotifications.length;
      },
      (error: ServiceError) => {
        this.message.error(error.message);
      }
    );
  }

  listNotifications() {
    this.notificationService.list().subscribe(
      (notifications) => {
        this.notifications = notifications;
        this.quantityNotifications = notifications.length;
      },
      (error: ServiceError) => {
        this.message.error(error.message);
      }
    );
  }

  openModalNotification() {
    this.listNotifications();
    this.isVisibleNotification = true;
  }


  closeModalNotification() {
    this.isVisibleNotification = false;
  }

  confirmMarkAsReadNotification(idNotification: number) {
    this.modal.confirm({
      nzTitle: 'Marcar como lida',
      nzContent: `
        <strong>Atenção</strong>: Tem certeza que deseja marcar como lida?
        <br>Essa ação resulta na remoção da notificação.`,
      nzOnOk: () => this.markAsReadNotification(idNotification),
      nzOkText: 'Confirmar',
    });
  }

  markAsReadNotification(idNotification: number) {
    this.notificationService.markAsReadNotification(idNotification).subscribe(
      () => {
        this.listNotifications();
      },
      (error: ServiceError) => {
        this.message.error(error.message);
      }
    );
  }

  confirmMarkAsReadAllNotification() {
    this.modal.confirm({
      nzTitle: 'Marcar como lida',
      nzContent: `
        <strong>Atenção</strong>: Tem certeza que deseja marcar todas as notificações como lidas?
        <br>Essa ação resultará na remoção de todas as notificações.`,
      nzOnOk: () => this.markAsReadAllNotification(),
      nzOkText: 'Confirmar',
    });
  }

  markAsReadAllNotification() {
    this.notifications.forEach(notification => {
      this.markAsReadNotification(notification.id);
    });
  }
}
