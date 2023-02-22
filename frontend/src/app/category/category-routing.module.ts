import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CategoryPageComponent } from './category-page.component';
import { CategoryCreatePageComponent } from './category-create-page.component';
import { CategoryEditPageComponent } from './category-edit-page.component';

const routes: Routes = [
  { path: '', component: CategoryPageComponent },
  { path: 'new', component: CategoryCreatePageComponent },
  { path: 'new/:id', component: CategoryCreatePageComponent },
  { path: ':id', component: CategoryEditPageComponent },
  { path: 'view/:id', component: CategoryEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CategoryRoutingModule { }
