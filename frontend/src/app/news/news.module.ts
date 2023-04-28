import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { NewsCreatePageComponent } from './news-create-page.component';
import { NewsEditPageComponent } from './news-edit-page.component';
import { NewsFormComponent } from './news-form.component';
import { NewsPageComponent } from './news-page.component';
import { NewsRoutingModule } from './news-routing.module';

@NgModule({
  declarations: [
    NewsPageComponent,
    NewsCreatePageComponent,
    NewsEditPageComponent,
    NewsFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    NewsRoutingModule
  ]
})
export class NewsModule { }
