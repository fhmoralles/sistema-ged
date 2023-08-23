import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/auth/auth.service';

@Component({
  selector: 'app-dashboard-layout',
  templateUrl: './dashboard-layout.component.html',
  styleUrls: ['./dashboard-layout.component.scss']
})
export class DashboardLayoutComponent implements OnInit {

  menuDashboard = { name: 'Mural de Avisos', link: '/dashboard', icon: 'dashboard', children: null };
  menuClient = { name: 'Cliente', link: '/client', icon: 'idcard', children: null };
  menuUser = { name: 'Usuário', link: '/user', icon: 'user', children: null };
  menuCategory = { name: 'Categoria', link: '/category', icon: 'group', children: null };
  menuDocument = { name: 'Documento', link: '/document', icon: 'group', children: null };
  menuDocumentClient = { name: 'Documento', link: '/document-client', icon: 'group', children: null };
  menuLibrary = { name: 'Biblioteca', link: '/library', icon: 'book', children: null };
  menuCollection = { name: 'Acervo', link: '/collection', icon: 'book', children: null };
  menuSubject = { name: 'Assunto', link: '/subject', icon: 'book', children: null };
  menuNews = { name: 'Notícias', link: '/news', icon: 'book', children: null };
  menuReport = { name: 'Relatorios', link: '', icon: 'form', children: [
    { name: 'Acesso', link: '/report-access', icon: 'file-text', children: null }
  ]};

  isCollapsed = false;
  isAdmin = false;
  isCompany = false;
  currentUser: any | null;

  menusView: any[] = [];

  constructor(
    private authService: AuthService,
    private router: Router,
  ) { }

  ngOnInit(): void {
    this.menusView = this.menus;
    this.currentUser = this.authService.currentUser;

    this.menusView = this.filterMenus();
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

    console.log('filter');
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
}
