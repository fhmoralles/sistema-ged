import { Component, EventEmitter, OnInit, Input, Output } from '@angular/core';
import { Location } from '@angular/common';
import { IdentificationService } from './IdentificationService';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-form-footer',
  templateUrl: './form-footer.component.html',
  styleUrls: ['./form-footer.component.scss']
})
export class FormFooterComponent implements OnInit {

  @Input() loading = false;
  @Input() disabledSave = false;
  @Input() saveContinue = false;
  @Input() saveNew = false;
  @Input() clone = false;
  @Input() objectId = -1;
  @Input() className: string;
  @Input() fromModal = false;
  @Output() buttonSubmitEmit = new EventEmitter();
  @Output() buttonCloneEmit = new EventEmitter();
  @Output() goBack = new EventEmitter();
  @Output() previousOrNext = new EventEmitter();
  nameNavigate = '';

  constructor(
    private identificationService: IdentificationService,
    private message: NzMessageService
    ) {
    }

  ngOnInit(): void {
    const pathName = window.location.pathname;
    this.nameNavigate = pathName.substring(pathName.indexOf('/'), pathName.lastIndexOf('/'));
  }

  emitGoBack() {
    this.goBack.emit();
  }

  goPreviousOrNext(goToNext: Boolean) {
    this.identificationService.getIdPreviousOrNext(this.className, this.objectId, goToNext)
      .pipe()
      .subscribe(
        (idDestiny) => {
          if (idDestiny.valueOf() > -1) {
            this.previousOrNext.emit(idDestiny);
            } else {
            this.message.error('Não há registros para edição');
          }
        },
        () => {
          this.loading = false;
        }
      );
  }

  emitSubmit() {
    this.buttonSubmitEmit.emit(false);
  }

  emitSubmitContinue() {
    this.buttonSubmitEmit.emit(true);
  }

}
