import { NgModule } from '@angular/core';

import { ThemeModule } from 'src/app/theme/theme.module';
import { SharedModule } from 'src/app/shared/shared.module';

import { PasswordResetPageComponent } from './password-reset-page.component';
import { PasswordResetRoutingModule } from './password-reset-routing.module';

@NgModule({
  declarations: [
    PasswordResetPageComponent,
  ],
  imports: [
    ThemeModule,
    SharedModule,
    PasswordResetRoutingModule,
  ]
})
export class PasswordResetModule { }
