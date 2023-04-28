import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/auth/auth.service';

@Component({
  selector: 'app-dashboard-layout',
  templateUrl: './dashboard-layout.component.html',
  styleUrls: ['./dashboard-layout.component.scss']
})
export class DashboardLayoutComponent implements OnInit {

  menuDashboard = { name: 'Dashboard', link: '/dashboard', icon: 'dashboard', children: null };
  menuClient = { name: 'Cliente', link: '/client', icon: 'idcard', children: null };
  menuUser = { name: 'Usuário', link: '/user', icon: 'user', children: null };
  menuCategory = { name: 'Categoria', link: '/category', icon: 'group', children: null };
  menuDocument = { name: 'Documento', link: '/document', icon: 'group', children: null };
  menuLibrary = { name: 'Biblioteca', link: '/library', icon: 'book', children: null };
  menuCollection = { name: 'Acervo', link: '/collection', icon: 'book', children: null };
  menuSubject = { name: 'Assunto', link: '/subject', icon: 'book', children: null };
  menuNews = { name: 'Notícias', link: '/news', icon: 'book', children: null };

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
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  hasLink(menu: any) {
    return menu.link && menu.link !== '';
  }

  accountConfiguration() {
    this.router.navigate(['/perfil', this.authService.currentUser?.id]);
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
      this.menuLibrary,
      this.menuCollection,
      this.menuSubject,
      this.menuNews
    ];
  }

}
