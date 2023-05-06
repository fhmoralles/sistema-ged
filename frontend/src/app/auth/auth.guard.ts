import { Injectable } from '@angular/core';
import { Router, CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, ActivatedRoute } from '@angular/router';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ServiceError } from '../shared/services/api.service';
import { AuthService } from './auth.service';


@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {

  constructor(
    private router: Router,
    private authService: AuthService,
    private message: NzMessageService,
  ) { }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    const token = route.queryParams.token;
    const pathName = window.location.pathname;

    if (token != null && token !== '') {
      this.authService.authenticateWithToken(token)
        .pipe()
        .subscribe(
          () => {
            const documentId = route.queryParams.documentId;
            if (documentId != null && documentId !== '') {
              this.router.navigate([pathName, documentId]);
            } else {
              this.router.navigate([pathName]);
            }
            return true;
          },
          (error: ServiceError) => {
            this.router.navigate(['/login']);
            this.message.error(error.message);
          }
        );
    } else {
      if (this.authService.isLoggedIn) {
        if (!this.authService.hasRoutePermission(pathName)) {
          setTimeout(() => {
            this.router.navigate(['/dashboard'])
          }, 100);
        }

        return true;
      }
    }

    this.router.navigate(['/login']);
    return false;
  }
}
