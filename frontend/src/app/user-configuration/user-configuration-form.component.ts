import { Component, OnInit, Input } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { AbstractFormComponent } from '../shared/utils/abstract-form-component';
import { Router } from '@angular/router';
import { passwordConfirmationValidation } from 'src/app/shared/utils/form-validators';
import { Client } from '../client/client.service';
import { AuthService } from '../auth/auth.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Type, UserFullDTO, UserService } from '../user/user.service';
import { isFormInvalid } from '../shared/utils/form-utils';
import { ServiceError } from '../shared/services/api.service';

@Component({
  selector: 'app-user-configuration-form',
  templateUrl: './user-configuration-form.component.html',
})
export class UserConfigurationFormComponent extends AbstractFormComponent implements OnInit {

  @Input() user: UserFullDTO | null = null;

  loadingClients = false;
  clientSelected = null;
  _clients: any[] = [];

  passwordVisible = true;
  password?: string;
  passwordVisibleConfirm = true;

  constructor(
    private userService: UserService,
    private fb: FormBuilder,
    private router: Router,
    message: NzMessageService,
    private authService: AuthService,
  ) {
    super(message);
  }

  ngOnInit(): void {
    this.get(this.authService.currentUser?.id!);
  }

  buildEditForm() {
    this.form = this.fb.group({
      id: [this.user?.id, [Validators.required]],
      name: [this.user?.name, [Validators.required]],
      email: [this.user?.email, [Validators.required, Validators.email]],
      password: ['', []],
      passwordConfirmation: ['', [passwordConfirmationValidation('password')]],
      active: [this.user?.active ? 'true' : 'false', [Validators.required]],
      lastLogin: [this.user?.lastLogin],
    });
  }

  get isAdmin() {
    return this.user?.type.includes(Type.ADMIN);
  }

  get isClient() {
    return this.user?.type.includes(Type.CLIENT);
  }

  get isTechnical() {
    return this.user?.type.includes(Type.TECHNICAL);
  }

  get successMessage() {
    return 'Usuário atualizado com sucesso';
  }

  submit() {
    if (isFormInvalid(this.form)) {
      return;
    }

    if (this.form.value.password?.length > 0 &&
      this.form.value.password?.length < 8) {
        this.message.error("A senha precisa ter no mínimo 8 caracteres.");
        return;
    }

    this.loading = true;

    this.doSubmit()
    .pipe(untilComponentDestroyed(this))
    .subscribe(
      (user) => {
        this.message.success("Perfil atualizado com sucesso!");
        this.authService.saveUserToLocalStorage(user);
        this.loading = false;
        setTimeout(() => {
          location.reload();
        }, 1000);
      },
      (e: ServiceError) => {
        this.loading = false;
        this.message.error(e.message);
      }
    );
  }

  doSubmit() {
    const params = {
      ...this.form.value,
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    return this.userService.updateProfile(this.user!.id, params);
  }

  afterSubmitSuccess(): void {
    this.router.navigate(['dashboard']);
  }

  get formClientsValue(): Client[] {
    return this.form.value.supervisedClients;
  }

  get(userId: number) {
    this.loading = true;
    this.userService.get(userId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        user => {
          this.loading = false;
          this.user = user;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/dashboard']);
          this.message.error(e.message);
        }
      );
  }

  handleGoBack() {
    this.router.navigate(['dashboard']);
  }

}
