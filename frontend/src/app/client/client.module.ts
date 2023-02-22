import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { ClientCreatePageComponent } from './client-create-page.component';
import { ClientEditPageComponent } from './client-edit-page.component';
import { ClientFormComponent } from './client-form.component';
import { ClientPageComponent } from './client-page.component';
import { ClientRoutingModule } from './client-routing.module';

@NgModule({
  declarations: [
    ClientPageComponent,
    ClientCreatePageComponent,
    ClientEditPageComponent,
    ClientFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    ClientRoutingModule
  ]
})
export class ClientModule { }
