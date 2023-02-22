import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { isFormInvalid } from 'src/app/shared/utils/form-utils';
import { ServiceError } from 'src/app/shared/services/api.service';
import { AuthService } from 'src/app/auth/auth.service';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent extends OnDestroyMixin implements OnInit {

  loginForm: UntypedFormGroup;
  passwordResetForm: UntypedFormGroup;

  showResetPassword = false;
  loading = false;
  qa = false;

  passwordVisible = false;
  password?: string;

  languages: any[] = [];
  translations: any[] = [];

  constructor(
    private fb: UntypedFormBuilder,
    private authService: AuthService,
    private router: Router,
    private message: NzMessageService
  ) {
    super();
  }

  ngOnInit(): void {

    this.qa = location.host.indexOf('qa.') >= 0;

    this.loginForm = this.fb.group({
      login: [null, [Validators.required, Validators.email]],
      password: [null, [Validators.required]],
    });

    this.passwordResetForm = this.fb.group({
      login: [null, [Validators.required, Validators.email]],
    });

  }

  submitLoginForm(): void {
    console.log("teste")
    if (isFormInvalid(this.loginForm)) {
      return;
    }

    this.loading = true;
    this.authService.login(this.loginForm.value.login, this.loginForm.value.password)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          localStorage.setItem('language', JSON.stringify(this.translations));
          this.router.navigate(['/dashboard']);
          this.loading = false;
        },
        (error: ServiceError) => {
          this.message.error(error.message);
          this.loading = false;
        }
      );
  }

  submitPasswordResetForm(): void {
    if (isFormInvalid(this.passwordResetForm)) {
      return;
    }

    this.loading = true;
    this.authService.requestPasswordReset(this.passwordResetForm.value.login)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.message.success('E-mail enviado com sucesso!');
          this.loading = false;
        },
        (error: ServiceError) => {
          this.message.error(error.message);
          this.loading = false;
        }
      );
  }
}
