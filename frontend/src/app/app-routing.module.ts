import { NgModule } from '@angular/core';
import { PreloadAllModules, RouterModule, Routes } from '@angular/router';
import { DashboardLayoutComponent } from './theme/dashboard-layout/dashboard-layout.component';
import { NotLoggedInGuard } from './auth/not-logged-in.guard';
import { AuthGuard } from './auth/auth.guard';

const routes: Routes = [
  {
    path: 'login',
    canActivate: [NotLoggedInGuard],
    loadChildren: () => import('./login/login.module').then(m => m.LoginModule)
  },
  {
    path: 'password-reset',
    canActivate: [NotLoggedInGuard],
    loadChildren: () => import('./password-reset/password-reset.module').then(m => m.PasswordResetModule)
  },
  {
    path: 'direct-link',
    canActivate: [NotLoggedInGuard, AuthGuard],
    loadChildren: () => import('./direct-link/direct-link.module').then(m => m.DirectLinkResetModule)
  },
  {
    path: '',
    component: DashboardLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadChildren: () => import('./dashboard/dashboard.module').then(m => m.DashboardModule) },
      { path: 'resume', loadChildren: () => import('./dashboard-resume/dashboard-resume.module').then(m => m.DashboardResumeModule) },
      { path: 'client', loadChildren: () => import('./client/client.module').then(m => m.ClientModule) },
      { path: 'user', loadChildren: () => import('./user/user.module').then(m => m.UserModule) },
      { path: 'category', loadChildren: () => import('./category/category.module').then(m => m.CategoryModule) },
      { path: 'document', loadChildren: () => import('./document/document.module').then(m => m.DocumentModule) },
      { path: 'document-client', loadChildren: () => import('./document/client-page/document-client.module').then(m => m.DocumentClientModule) },
      { path: 'document-link', loadChildren: () => import('./document-link/document-link.module').then(m => m.DocumentLinkModule) },
      { path: 'library', loadChildren: () => import('./library/library.module').then(m => m.LibraryModule) },
      { path: 'collection', loadChildren: () => import('./collection/collection.module').then(m => m.CollectionModule) },
      { path: 'news', loadChildren: () => import('./news/news.module').then(m => m.NewsModule) },
      { path: 'subject', loadChildren: () => import('./subject/subject.module').then(m => m.SubjectModule) },
      { path: 'user-config', loadChildren: () => import('./user-configuration/user-configuration.module')      
        .then(m => m.UserConfigurationModule) },
        { path: 'report-access', loadChildren: () => import('./report/access/access.module')
        .then(m => m.ReportAccessModule) },
    ]
  },
  { path: '**', redirectTo: '' },
];

@NgModule({
  imports: [
    RouterModule.forRoot(
      routes,
      {
    preloadingStrategy: PreloadAllModules,
    scrollPositionRestoration: 'top'
}
    )
  ],
  exports: [RouterModule]
})
export class AppRoutingModule { }
