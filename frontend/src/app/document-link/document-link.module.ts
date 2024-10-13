import { NgModule } from '@angular/core';

import { ThemeModule } from 'src/app/theme/theme.module';
import { SharedModule } from 'src/app/shared/shared.module';

import { DocumentLinkPageComponent } from './document-link-page.component';
import { DocumentLinkRoutingModule } from './document-link-routing.module';

@NgModule({
  declarations: [
    DocumentLinkPageComponent,
  ],
  imports: [
    ThemeModule,
    SharedModule,
    DocumentLinkRoutingModule,
  ]
})
export class DocumentLinkModule { }
