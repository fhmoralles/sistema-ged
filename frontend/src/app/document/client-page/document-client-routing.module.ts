import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DocumentClientPageComponent } from './document-client-page.component';

const routes: Routes = [
  { path: '', component: DocumentClientPageComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DocumentClientRoutingModule { }
