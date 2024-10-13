import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DirectLinkPageComponent } from './direct-link-page.component';

const routes: Routes = [
  { path: '', component: DirectLinkPageComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DirectLinkRoutingModule { }
