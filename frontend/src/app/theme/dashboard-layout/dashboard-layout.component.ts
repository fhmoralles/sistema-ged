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
  menuClient = { name: 'Cliente', link: '/clientes', icon: 'idcard', children: null };
  menuUser = { name: 'Usuário', link: '/usuarios', icon: 'user', children: null };
  menuCategory = { name: 'Categoria', link: '/categorias', icon: 'group', children: null };
  menuDocument = { name: 'Documento', link: '/documentos', icon: 'group', children: null };
  menuLibrary = { name: this.authService.menuLibraryName, link: '/biblioteca', icon: 'book', children: null };
  menuDocumentsClient = { name: this.authService.menuDocumentsClientName, link: '/documentos-cliente', icon: 'book', children: null };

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
    console.log(this.authService.menuLibraryName)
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
      this.menuDocumentsClient
    ];
  }

}
