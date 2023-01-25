import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { CategoryCreatePageComponent } from './category-create-page.component';
import { CategoryEditPageComponent } from './category-edit-page.component';
import { CategoryFormComponent } from './category-form.component';
import { CategoryPageComponent } from './category-page.component';
import { CategoryRoutingModule } from './category-routing.module';

@NgModule({
  declarations: [
    CategoryPageComponent,
    CategoryCreatePageComponent,
    CategoryEditPageComponent,
    CategoryFormComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    CategoryRoutingModule
  ]
})
export class CategoryModule { }
