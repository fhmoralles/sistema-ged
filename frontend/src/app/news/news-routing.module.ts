import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { NewsPageComponent } from './news-page.component';
import { NewsCreatePageComponent } from './news-create-page.component';
import { NewsEditPageComponent } from './news-edit-page.component';

const routes: Routes = [
  { path: '', component: NewsPageComponent },
  { path: 'new', component: NewsCreatePageComponent },
  { path: ':id', component: NewsEditPageComponent },
  { path: 'view/:id', component: NewsEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class NewsRoutingModule { }
