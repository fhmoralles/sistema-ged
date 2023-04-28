import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SubjectPageComponent } from './subject-page.component';
import { SubjectCreatePageComponent } from './subject-create-page.component';
import { SubjectEditPageComponent } from './subject-edit-page.component';

const routes: Routes = [
  { path: '', component: SubjectPageComponent },
  { path: 'new', component: SubjectCreatePageComponent },
  { path: ':id', component: SubjectEditPageComponent },
  { path: 'view/:id', component: SubjectEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class SubjectRoutingModule { }
