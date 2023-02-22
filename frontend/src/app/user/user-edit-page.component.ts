import { Component, OnInit } from '@angular/core';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { UserBasicDTO, UserFullDTO, UserService } from './user.service';

@Component({
  selector: 'app-user-edit-page',
  templateUrl: './user-edit-page.component.html'
})
export class UserEditPageComponent extends OnDestroyMixin implements OnInit {

  user: UserFullDTO;

  loading = false;

  constructor(
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
    private message: NzMessageService
  ) {
    super();
  }

  ngOnInit(): void {
    this.route.params
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        ({ id }) => this.get(id)
      );
  }

  get(userId: number) {
    this.loading = true;
    this.userService.get(userId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (user) => {
          this.loading = false;
          this.user = user;
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/user']);
          this.message.error(e.message);
        }
      );
  }

  get isEditing() {
    return this.router.url.indexOf('view') === -1;
  }

}
