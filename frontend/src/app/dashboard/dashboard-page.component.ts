import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Router } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  selector: 'app-dashboard-page',
  templateUrl: './dashboard-page.component.html',
})
export class DashboardPageComponent extends CheckPermissoesPageComponent implements OnInit {

  user: any;

  constructor(
    protected router: Router,
    protected location: Location,
    protected authService: AuthService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.user = this.authService.currentUser;
  }

  get welcomeMessage() {
    if (this.user == null) {
      return `Hello, User!`;
    }
    return `Hello, ${this.user.name}!`;
  }

}
