import { UntypedFormGroup } from '@angular/forms';

export function validateForm(form: UntypedFormGroup) {
  for (const control of Object.values(form.controls)) {
    if (control instanceof UntypedFormGroup) {
      validateForm(control);
    }

    control.markAsDirty();
    control.updateValueAndValidity();
  }
}

export function isFormInvalid(form: UntypedFormGroup) {
  validateForm(form);
  return form.invalid;
}
