import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { DocumentsClientPageComponent } from './documents-client-page.component';
import { DocumentsClientRoutingModule } from './documents-client-routing.module';

@NgModule({
  declarations: [
    DocumentsClientPageComponent,
  ],
  imports: [
    SharedModule,
    ThemeModule,
    DocumentsClientRoutingModule
  ]
})
export class DocumentsClientModule { }
