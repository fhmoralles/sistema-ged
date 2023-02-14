import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { LibraryPageComponent } from './library-page.component';
import { LibraryRoutingModule } from './library-routing.module';

@NgModule({
  declarations: [
    LibraryPageComponent,
  ],
  imports: [
    SharedModule,
    ThemeModule,
    LibraryRoutingModule
  ]
})
export class LibraryModule { }
