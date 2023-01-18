import { Inject, Injectable, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { Location } from '@angular/common';
import { AbstractFormComponent } from './abstract-form-component';
import { NzMessageService } from 'ng-zorro-antd/message';

@Injectable()
export abstract class CheckPermissoesFormComponent extends AbstractFormComponent implements OnInit {

  @Inject(AuthService) protected authService: AuthService;
  @Inject(Router) protected router: Router;
  @Inject(Location) protected location: Location;

  configPt = {
    placeholder: '',
    tabsize: 2,
    height: '200px',
    uploadImagePath: '/api/upload',
    toolbar: [
        ['misc', ['codeview', 'undo', 'redo']],
        ['style', ['bold', 'italic', 'underline', 'clear']],
        ['font', ['bold', 'italic', 'underline', 'strikethrough', 'superscript', 'subscript', 'clear']],
        ['fontsize', ['fontname', 'fontsize', 'color']],
        ['para', ['style', 'ul', 'ol', 'paragraph', 'height']],
        ['insert', ['table', 'picture', 'link', 'video', 'hr']]
    ],
    fontNames: ['Helvetica', 'Arial', 'Arial Black', 'Comic Sans MS', 'Courier New', 'Roboto', 'Times']
  };

  menu = '';

  protected constructor(
    message: NzMessageService
  ) {
    super(message);
  }

  ngOnInit(): void {
    this.menu = this.removeBar(this.router.url);
    if (this.authService.isCompany) {
      const partes = this.menu.split('/');
      this.menu = partes[0];
      let canOpen = false;
      canOpen = true;
      if (partes[1].includes('new')) {
        canOpen = this.canCreate();
      } else {
        canOpen = this.canEdit();
      }

      if (!canOpen) {
        this.location.back();
      }
   }
  }

  public canCreate() {
    return this.authService.isAdmin || this.authService.canCreate(this.menu);
  }

  public canEdit() {
    return this.authService.isAdmin || this.authService.canEdit(this.menu);
  }

  private removeBar(menu: string) {
    return menu.replace('/', '');
  }

}
