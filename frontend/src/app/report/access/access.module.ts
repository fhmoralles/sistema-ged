import { NgModule } from '@angular/core';
import { ReportAccessPageComponent } from './access-page.component';
import { ReportAccessRoutingModule } from './access-routing.module';
import { SharedModule } from 'src/app/shared/shared.module';
import { ThemeModule } from 'src/app/theme/theme.module';

@NgModule({
  declarations: [
    ReportAccessPageComponent,
  ],
  imports: [
    SharedModule,
    ThemeModule,
    ReportAccessRoutingModule
  ]
})
export class ReportAccessModule { }
