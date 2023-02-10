import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DocumentPageComponent } from './document-page.component';
import { DocumentCreatePageComponent } from './document-create-page.component';
import { DocumentEditPageComponent } from './document-edit-page.component';

const routes: Routes = [
  { path: '', component: DocumentPageComponent },
  { path: 'new', component: DocumentCreatePageComponent },
  { path: ':id', component: DocumentEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DocumentRoutingModule { }
