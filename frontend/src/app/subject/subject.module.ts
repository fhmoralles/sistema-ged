import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { SubjectCreatePageComponent } from './subject-create-page.component';
import { SubjectEditPageComponent } from './subject-edit-page.component';
import { SubjectFormComponent } from './subject-form.component';
import { SubjectPageComponent } from './subject-page.component';
import { SubjectRoutingModule } from './subject-routing.module';

@NgModule({
  declarations: [
    SubjectPageComponent,
    SubjectCreatePageComponent,
    SubjectEditPageComponent,
    SubjectFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    SubjectRoutingModule
  ]
})
export class SubjectModule { }
