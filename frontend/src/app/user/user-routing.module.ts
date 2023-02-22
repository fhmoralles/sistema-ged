import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { UserPageComponent } from './user-page.component';
import { UserCreatePageComponent } from './user-create-page.component';
import { UserEditPageComponent } from './user-edit-page.component';

const routes: Routes = [
  { path: '', component: UserPageComponent },
  { path: 'new', component: UserCreatePageComponent },
  { path: ':id', component: UserEditPageComponent },
  { path: 'view/:id', component: UserEditPageComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class UserRoutingModule { }
