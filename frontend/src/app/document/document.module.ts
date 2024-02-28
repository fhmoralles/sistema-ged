import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { DocumentCreatePageComponent } from './document-create-page.component';
import { DocumentEditPageComponent } from './document-edit-page.component';
import { DocumentFormComponent } from './document-form.component';
import { DocumentPageComponent } from './document-page.component';
import { DocumentRoutingModule } from './document-routing.module';

@NgModule({
  declarations: [
    DocumentPageComponent,
    DocumentCreatePageComponent,
    DocumentEditPageComponent,
    //DocumentFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    DocumentRoutingModule
  ]
})
export class DocumentModule { }
