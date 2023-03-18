import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CollectionPageComponent } from './collection-page.component';

const routes: Routes = [
  { path: '', component: CollectionPageComponent },
  { path: ':documentId', component: CollectionPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CollectionRoutingModule { }
