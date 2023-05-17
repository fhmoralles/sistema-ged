import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { UserConfigurationRoutingModule } from './user-configuration-routing.module';
import { UserConfigurationFormComponent } from './user-configuration-form.component';

@NgModule({
  declarations: [
    UserConfigurationFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    UserConfigurationRoutingModule
  ]
})
export class UserConfigurationModule { }
