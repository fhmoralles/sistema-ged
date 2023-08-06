import { NgModule } from '@angular/core';
import { DocumentClientPageComponent } from './document-client-page.component';
import { DocumentClientRoutingModule } from './document-client-routing.module';
import { SharedModule } from 'src/app/shared/shared.module';
import { ThemeModule } from 'src/app/theme/theme.module';

@NgModule({
  declarations: [
    DocumentClientPageComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    DocumentClientRoutingModule
  ]
})
export class DocumentClientModule { }
