import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DocumentsClientPageComponent } from './documents-client-page.component';

const routes: Routes = [
  { path: '', component: DocumentsClientPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DocumentsClientRoutingModule { }
