import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DocumentLinkPageComponent } from './document-link-page.component';

const routes: Routes = [
  { path: ':type/:id', component: DocumentLinkPageComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DocumentLinkRoutingModule { }
