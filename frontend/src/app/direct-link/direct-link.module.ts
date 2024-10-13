import { NgModule } from '@angular/core';

import { ThemeModule } from 'src/app/theme/theme.module';
import { SharedModule } from 'src/app/shared/shared.module';

import { DirectLinkPageComponent } from './direct-link-page.component';
import { DirectLinkRoutingModule } from './direct-link-routing.module';

@NgModule({
  declarations: [
    DirectLinkPageComponent,
  ],
  imports: [
    ThemeModule,
    SharedModule,
    DirectLinkRoutingModule,
  ]
})
export class DirectLinkResetModule { }
