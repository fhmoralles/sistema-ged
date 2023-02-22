import { NgModule } from '@angular/core';

import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';

import { AddressFormComponent } from './address-form.component';

@NgModule({
  declarations: [
    AddressFormComponent,
  ],
  imports: [
    SharedModule,
    ThemeModule,
  ],
  exports: [
    AddressFormComponent,
  ]
})
export class AddressModule { }
