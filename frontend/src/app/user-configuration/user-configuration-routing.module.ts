import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { UserConfigurationFormComponent } from './user-configuration-form.component';

const routes: Routes = [
  { path: '', component: UserConfigurationFormComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class UserConfigurationRoutingModule { }
