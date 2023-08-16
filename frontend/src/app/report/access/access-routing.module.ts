import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ReportAccessPageComponent } from './access-page.component';

const routes: Routes = [
  { path: '', component: ReportAccessPageComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ReportAccessRoutingModule { }
