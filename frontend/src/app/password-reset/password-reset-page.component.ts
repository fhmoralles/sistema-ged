import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UntypedFormBuilder, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { AuthService } from 'src/app/auth/auth.service';
import { AbstractFormComponent } from '../shared/utils/abstract-form-component';
import { passwordConfirmationValidation } from '../shared/utils/form-validators';

@Component({
  selector: 'app-password-reset-page',
  templateUrl: './password-reset-page.component.html',
  styleUrls: ['./password-reset-page.component.scss']
})
export class PasswordResetPageComponent extends AbstractFormComponent implements OnInit {

  token: string;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private fb: UntypedFormBuilder,
    message: NzMessageService,
  ) {
    super(message);
  }

  ngOnInit(): void {
    const { token } = this.route.snapshot.queryParams;
    this.token = token;

    if (token == null) {
      this.router.navigate(['/login']);
    }

    this.form = this.fb.group({
      newPassword: [null, [Validators.required]],
      passwordConfirmation: [null, [Validators.required, passwordConfirmationValidation('newPassword')]],
    });
  }

  get successMessage() {
    return 'Senha alterada com sucesso!';
  }

  doSubmit() {
    return this.authService.updatePassword(this.token, this.form.value.newPassword);
  }

  goBack() {
    this.router.navigate(['/']);
  }

  afterSubmitSuccess() {
    this.router.navigate(['/login']);
  }

}
