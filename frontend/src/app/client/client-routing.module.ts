import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ClientPageComponent } from './client-page.component';
import { ClientCreatePageComponent } from './client-create-page.component';
import { ClientEditPageComponent } from './client-edit-page.component';

const routes: Routes = [
  { path: '', component: ClientPageComponent },
  { path: 'new', component: ClientCreatePageComponent },
  { path: ':id', component: ClientEditPageComponent },
  { path: 'view/:id', component: ClientEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ClientRoutingModule { }
