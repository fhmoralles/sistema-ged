import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { SubjectDTO, SubjectService } from './subject.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Component({
  selector: 'app-subject-form',
  templateUrl: './subject-form.component.html',
  styleUrls: ['./subject.component.scss']
})
export class SubjectFormComponent extends CheckPermissoesFormComponent implements OnInit, AfterViewInit {

  @Input() subject: SubjectDTO | null = null;

  constructor(
    private subjectService: SubjectService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    protected message: NzMessageService,
    private cdr: ChangeDetectorRef
  ) {
    super(message);
  }

  ngOnInit(): void {
    super.ngOnInit();
    if (this.isCreating) {
      this.buildCreateForm();
    } else {
      this.buildEditForm();
    }
  }

  ngAfterViewInit(): void {

  }

  buildCreateForm() {
    this.form = this.fb.group({
      name: [null, [Validators.required]],
    });
  }

  buildEditForm() {
    this.form = this.fb.group({
      name: [this.subject?.name, [Validators.required]],
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.subject === null;
  }

  get successMessage() {
    return this.isCreating ? 'Assunto criado com sucesso' : 'Assunto atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['subject']);
  }

  doSubmit() {

    const params = {
      ...this.form.value,
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    if (this.isCreating) {
      return this.subjectService.create(params);
    } else {
      return this.subjectService.update(this.subject!.id, params);
    }
  }

  afterSubmitSuccess(subject: SubjectDTO, continuar: boolean): void {
    if (continuar) {
      this.get(subject.id);
    } else {
      this.router.navigate(['subject']);
    }
  }

  handlePreviousOrNext(subjectId: number) {
    this.get(subjectId);
    this.router.navigate(['subject', subjectId]);
  }

  get(subjectId: number) {
    this.loading = true;
    this.subjectService.get(subjectId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (subject) => {
          this.loading = false;
          this.subject = subject;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/subject']);
          this.message.error(e.message);
        }
      );
  }

}
