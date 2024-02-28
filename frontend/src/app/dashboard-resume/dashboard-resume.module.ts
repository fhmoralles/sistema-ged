import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { DashboardResumeRoutingModule } from './dashboard-routing.module';
import { DashboardResumePageComponent } from './dashboard-resume-page.component';


@NgModule({
  declarations: [
    DashboardResumePageComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    DashboardResumeRoutingModule,
  ]
})
export class DashboardResumeModule { }
