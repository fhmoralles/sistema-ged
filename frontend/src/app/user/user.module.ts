import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { UserCreatePageComponent } from './user-create-page.component';
import { UserEditPageComponent } from './user-edit-page.component';
import { UserFormComponent } from './user-form.component';
import { UserPageComponent } from './user-page.component';
import { UserRoutingModule } from './user-routing.module';

@NgModule({
  declarations: [
    UserPageComponent,
    UserCreatePageComponent,
    UserEditPageComponent,
    UserFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    UserRoutingModule
  ]
})
export class UserModule { }
