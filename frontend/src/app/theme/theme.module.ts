// Angular
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

// NG-ZORRO
import { NZ_CONFIG, NzConfig } from 'ng-zorro-antd/core/config';
import { NZ_I18N, pt_BR } from 'ng-zorro-antd/i18n';
import { NzLayoutModule } from 'ng-zorro-antd/layout';
import { NzMenuModule } from 'ng-zorro-antd/menu';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCheckboxModule } from 'ng-zorro-antd/checkbox';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzAlertModule } from 'ng-zorro-antd/alert';
import { NzMessageModule } from 'ng-zorro-antd/message';
import { NzAvatarModule } from 'ng-zorro-antd/avatar';
import { NzToolTipModule } from 'ng-zorro-antd/tooltip';
import { NzDropDownModule } from 'ng-zorro-antd/dropdown';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzCollapseModule } from 'ng-zorro-antd/collapse';
import { NzPaginationModule } from 'ng-zorro-antd/pagination';
import { NzDividerModule } from 'ng-zorro-antd/divider';
import { NzTagModule } from 'ng-zorro-antd/tag';
import { NzModalModule } from 'ng-zorro-antd/modal';
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzOutletModule } from 'ng-zorro-antd/core/outlet';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzTimePickerModule } from 'ng-zorro-antd/time-picker';
import { NzTabSetComponent, NzTabsModule } from 'ng-zorro-antd/tabs';
import { NzPopoverModule } from 'ng-zorro-antd/popover';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzResultModule } from 'ng-zorro-antd/result';
import { NzSkeletonModule } from 'ng-zorro-antd/skeleton';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzStatisticModule } from 'ng-zorro-antd/statistic';
import { NzUploadModule } from 'ng-zorro-antd/upload';
import { NzEmptyModule } from 'ng-zorro-antd/empty';
import { NzProgressModule } from 'ng-zorro-antd/progress';
import { NzSwitchModule } from 'ng-zorro-antd/switch';
import { NzAffixModule } from 'ng-zorro-antd/affix';
import { NzCarouselModule } from 'ng-zorro-antd/carousel';
import { NzCommentModule } from 'ng-zorro-antd/comment';
import { NzListModule } from 'ng-zorro-antd/list';
import { NzBadgeModule } from 'ng-zorro-antd/badge';

// Others
import { QuillConfig, QuillModule } from 'ngx-quill';


// App
import { tips } from './validation-tips';
import { SharedModule } from '../shared/shared.module';
import { IconsProviderModule } from './icons-provider.module';
import { DashboardLayoutComponent } from './dashboard-layout/dashboard-layout.component';
import { PageHeaderComponent } from './page-header/page-header.component';
import { CrudTableComponent } from './crud-table/crud-table.component';
import { FormFooterComponent } from './form-footer/form-footer.component';
import { EnumTagComponent } from './enum-tag/enum-tag.component';
import { CnpjInputComponent } from './cnpj-input/cnpj-input.component';
import { CpfInputComponent } from './cpf-input/cpf-input.component';
import { ActiveStatusTagComponent } from './active-status-tag/active-status-tag.component';
import { DocumentUploadComponent } from './document-upload/document-upload.component';
import { CalendarModule, DateAdapter } from 'angular-calendar';
import { adapterFactory } from 'angular-calendar/date-adapters/date-fns';
import { FileUploadComponent } from './file-upload/file-upload.component';
import { ImageUploadComponent } from './image-upload/image-upload.component';
import { NgxSummernoteModule } from 'ngx-summernote';
import { NzTreeViewModule } from 'ng-zorro-antd/tree-view';
import { NzTreeSelectModule } from 'ng-zorro-antd/tree-select';
import { GridFilesComponent } from './grid-files/grid-files.component';
import { DocumentCommentComponent } from '../document/document-comment/document-comment.component';
import { PdfJsViewerModule } from 'ng2-pdfjs-viewer'; // <-- Import PdfJsViewerModule module
import { PdfViewerModule } from 'ng2-pdf-viewer';
import { VgCoreModule } from '@videogular/ngx-videogular/core';
import { VgControlsModule } from '@videogular/ngx-videogular/controls';
import { VgOverlayPlayModule } from '@videogular/ngx-videogular/overlay-play';
import { VgBufferingModule } from '@videogular/ngx-videogular/buffering';
import { SafeHtmlPipe } from '../shared/pipes/safe-html.pipe';
import { DocumentFormComponent } from '../document/document-form.component';

const publicComponents = [
  DashboardLayoutComponent,
  PageHeaderComponent,
  CrudTableComponent,
  FormFooterComponent,
  EnumTagComponent,
  CnpjInputComponent,
  CpfInputComponent,
  ActiveStatusTagComponent,
  DocumentUploadComponent,
  FileUploadComponent,
  ImageUploadComponent,
  GridFilesComponent,
  SafeHtmlPipe,
  DocumentCommentComponent,
  DocumentFormComponent  
];

const publicModules = [
  // ng-zorro
  IconsProviderModule,
  NzLayoutModule,
  NzMenuModule,
  NzFormModule,
  NzInputModule,
  NzInputNumberModule,
  NzButtonModule,
  NzCheckboxModule,
  NzCardModule,
  NzAlertModule,
  NzMessageModule,
  NzAvatarModule,
  NzToolTipModule,
  NzDropDownModule,
  NzTableModule,
  NzPaginationModule,
  NzDividerModule,
  NzTagModule,
  NzModalModule,
  NzRadioModule,
  NzSelectModule,
  NzOutletModule,
  NzDatePickerModule,
  NzTimePickerModule,
  NzTabsModule,
  NzPopoverModule,
  NzSpinModule,
  NzResultModule,
  NzSkeletonModule,
  NzDescriptionsModule,
  NzStatisticModule,
  NzUploadModule,
  NzEmptyModule,
  NzProgressModule,
  NzSwitchModule,
  NzCollapseModule,
  CalendarModule,
  NzAffixModule,
  NzCarouselModule,
  NgxSummernoteModule,
  NzTreeViewModule,
  NzTreeSelectModule,
  NzBadgeModule,
  NzCommentModule,
  NzListModule
];

const ngZorroConfig: NzConfig = {
  form: {
    nzAutoTips: tips,
  },
};

const quillConfig: QuillConfig = {
  placeholder: '',
  modules: {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      ['clean'],
    ]
  }
};

@NgModule({
  declarations: [
    ...publicComponents,
  ],
  imports: [
    CommonModule,
    SharedModule,
    ...publicModules,
    QuillModule.forRoot(quillConfig),
    CalendarModule.forRoot({
      provide: DateAdapter,
      useFactory: adapterFactory,
    }),
    PdfJsViewerModule,
    PdfViewerModule,
    VgCoreModule,
    VgControlsModule,
    VgOverlayPlayModule,
    VgBufferingModule    
  ],
  exports: [
    ...publicModules,
    ...publicComponents,
    QuillModule,
    CalendarModule
  ],
  providers: [
    { provide: NZ_I18N, useValue: pt_BR },
    { provide: NZ_CONFIG, useValue: ngZorroConfig },
  ],
})
export class ThemeModule { }
