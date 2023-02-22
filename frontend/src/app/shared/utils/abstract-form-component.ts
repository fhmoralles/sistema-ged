import { Observable } from 'rxjs';
import { isFormInvalid } from './form-utils';
import { UntypedFormGroup } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ServiceError } from '../services/api.service';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

export abstract class AbstractFormComponent extends OnDestroyMixin {

  form: UntypedFormGroup;
  loading = false;

  constructor(protected message: NzMessageService) {
    super();
  }

  submit(continuar = false) {
    console.log(continuar);
    if (isFormInvalid(this.form)) {
      this.message.warning('Dados Inválidos! Verifique os campos obrigatórios.');
      return;
    }

    this.loading = true;
    this.doSubmit()
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (result) => {
          this.loading = false;

          if (this.successMessage != null) {
            this.message.success(this.successMessage);
          }

          this.afterSubmitSuccess(result, continuar);
        },
        (e: ServiceError) => {
          this.loading = false;
          this.message.error(e.message);
          this.afterSubmitError(e);
        }
      );
  }

  abstract doSubmit(): Observable<any>;

  get successMessage(): string | null {
    return null;
  }

  afterSubmitSuccess(_result: any, _continuar: boolean): void { }

  afterSubmitError(_error: ServiceError): void { }

  selectItemTypeCompare(o1: any, o2: any) {
    if (o1 !== null && o1 !== undefined && o1.id !== null && o1.id !== undefined &&
      o2 !== null && o2 !== undefined) {
      return o1.id === o2;
    } else {
      return false;
    }
  }
}
