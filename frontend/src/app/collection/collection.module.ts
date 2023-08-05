import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ThemeModule } from '../theme/theme.module';
import { CollectionPageComponent } from './collection-page.component';
import { CollectionRoutingModule } from './collection-routing.module';

@NgModule({
  declarations: [
    CollectionPageComponent
  ],
  imports: [
    SharedModule,
    ThemeModule,
    CollectionRoutingModule
  ]
})
export class CollectionModule { }
