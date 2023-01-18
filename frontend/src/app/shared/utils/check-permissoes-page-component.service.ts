import { OnDestroyMixin } from '@w11k/ngx-componentdestroyed';
import { Inject, Injectable, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { Location } from '@angular/common';

@Injectable()
export abstract class CheckPermissoesPageComponent extends OnDestroyMixin implements OnInit {

  @Inject(AuthService) protected authService: AuthService;
  @Inject(Router) protected router: Router;
  @Inject(Location) protected location: Location;

  menu = '';

  protected constructor() {
    super();
  }

  ngOnInit(): void {
    this.menu = this.removeBar(this.router.url);
  }

 

  private removeBar(menu: string) {
    return menu.replace('/', '');
  }

}
