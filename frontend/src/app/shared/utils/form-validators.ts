import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';
import { createDateWithoutBars } from './date-utils';

export function requiredIfOtherField(otherField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const otherFieldValue = control.parent?.get(otherField)?.value;
    return otherFieldValue ? { required: true } : null;
  };
}

export function requiredIfValorPositivo(otherField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const fieldValue = control.value;
    const otherFieldValue = control.parent?.get(otherField)?.value;

    if (fieldValue == null || fieldValue === '') {
      if (otherFieldValue && otherFieldValue.valorTotal > 0) {
        return {required: true};
      }
    }

    return null;
  };
}

export function requiredIfListIncludesOtherField(otherField: string, lista: any[]): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const otherFieldValue = control.parent?.get(otherField)?.value;
    return lista.includes(otherFieldValue) && control.value === null ? { required: true } : null;
  };
}

export function passwordConfirmationValidation(otherField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const otherFieldValue = control.parent?.get(otherField)?.value;

    return control.value === otherFieldValue ? null : { passwordConfirm: true };
  };
}

export function cepValidator(control: AbstractControl):  ValidationErrors | null {
  const value = control.value?.trim();

  if (value == null || value.length === 0) {
    return null;
  }

  return control.value?.trim().length === 8 ? null : { cep: true };
}

export function selectionValidation(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const selectValue = control.value;

    return (selectValue == null || selectValue === '') ? {required: true} : null;
  };
}

export function rgValidationWithBirthday(dataField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const rgValue = control.value;

    const dataValue = control.parent?.get(dataField)?.value;
    const dataFormatada = createDateWithoutBars(dataValue);

    let age = 0;
    if (dataFormatada != null) {

      const today = new Date();
      const ageDifMs = today.getTime() - dataFormatada.getTime();
      const ageDate = new Date(ageDifMs); // miliseconds from epoch
      age = Math.abs(ageDate.getUTCFullYear() - 1970);
    }

    if (age > 18 && (rgValue == null || rgValue === '')) {
      return {rgMaiorIdade: true};
    }
    return null;

  };
}

export function cpfValidationWithBirthday(dataField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const cpfValue = control.value;

    const dataValue = control.parent?.get(dataField)?.value;
    const dataFormatada = createDateWithoutBars(dataValue);

    let age = 0;
    if (dataFormatada != null) {

      const today = new Date();
      const ageDifMs = today.getTime() - dataFormatada.getTime();
      const ageDate = new Date(ageDifMs); // miliseconds from epoch
      age = Math.abs(ageDate.getUTCFullYear() - 1970);
    }

    if (age < 18) {

      if (cpfValue == null || cpfValue === '') {
        return null;
      }

      if (!validateCPF(cpfValue)) {
        return {cpf: true};
      }

      return null;

    } else {

      if (cpfValue == null || cpfValue === '') {
        return {cpfMaiorIdade: true};
      }

      if (!validateCPF(cpfValue)) {
        return {cpf: true};
      }

      return null;
    }

  };
}

export function cpfValidationIfValorPositivo(otherField: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const cpfValue = control.value;
    const otherFieldValue = control.parent?.get(otherField)?.value;

    if (cpfValue == null || cpfValue === '') {
      if (otherFieldValue && otherFieldValue.valorTotal > 0) {
        return {required: true};
      } else {
        return null;
      }
    }

    return validateCPF(cpfValue) ? null : {cpf: true};
  };
}

export function cpfValidation(optional = false): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const cpfValue = control.value;

    if (cpfValue == null || cpfValue === '') {
      if (optional) {
        return null;
      } else {
        return {required: true};
      }
    }

    return validateCPF(cpfValue) ? null : {cpf: true};
  };
}

export function validateCPF(cpf: string) {
  let soma;
  let resto;
  soma = 0;
  if (cpf === '00000000000') {
    return false;
  }

  for (let i = 1; i <= 9; i++) {
    soma = soma + Number(cpf.substring(i - 1, i)) * (11 - i);
  }
  resto = (soma * 10) % 11;

  if ((resto === 10) || (resto === 11)) {
    resto = 0;
  }
  if (resto !== Number(cpf.substring(9, 10)) ) {
    return false;
  }

  soma = 0;
  for (let i = 1; i <= 10; i++) {
    soma = soma + Number(cpf.substring(i - 1, i)) * (12 - i);
  }
  resto = (soma * 10) % 11;

  if ((resto === 10) || (resto === 11)) {
    resto = 0;
  }
  if (resto !== Number(cpf.substring(10, 11))) {
    return false;
  }
  return true;
}

export function cnpjValidation(isRequired: boolean): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const cnpjValue = control.value;
    if (cnpjValue == null || cnpjValue === '') {
      return isRequired ? {required: true} : null;
    }

    return validarCNPJ(cnpjValue) ? null : {cnpj: true};
  };
}

export function parcelasMaximasValidation(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {

    const numValue = control.value;

    return numValue && numValue > 12  ? {parcelasMaximas: true} : null;
  };
}

export function validarCNPJ(cnpj: string) {

  cnpj = cnpj.replace(/[^\d]+/g, '');

  if (cnpj === '') {
    return false;
  }

  if (cnpj.length !== 14) {
    return false;
  }

  // Elimina CNPJs invalidos conhecidos
  if (cnpj === '00000000000000' ||
      cnpj === '11111111111111' ||
      cnpj === '22222222222222' ||
      cnpj === '33333333333333' ||
      cnpj === '44444444444444' ||
      cnpj === '55555555555555' ||
      cnpj === '66666666666666' ||
      cnpj === '77777777777777' ||
      cnpj === '88888888888888' ||
      cnpj === '99999999999999') {
    return false;
  }

  // Valida DVs
  let tamanho = cnpj.length - 2;
  let numeros = cnpj.substring(0, tamanho);
  const digitos = cnpj.substring(tamanho);
  let soma = 0;
  let pos = tamanho - 7;
  for (let i = tamanho; i >= 1; i--) {
    soma += Number(numeros.charAt(tamanho - i)) * pos--;
    if (pos < 2) {
      pos = 9;
    }
  }
  let resultado = soma % 11 < 2 ? 0 : 11 - soma % 11;
  if (resultado !== Number(digitos.charAt(0))) {
    return false;
  }

  tamanho = tamanho + 1;
  numeros = cnpj.substring(0, tamanho);
  soma = 0;
  pos = tamanho - 7;
  for (let i = tamanho; i >= 1; i--) {
    soma += Number(numeros.charAt(tamanho - i)) * pos--;
    if (pos < 2) {
      pos = 9;
    }
  }
  resultado = soma % 11 < 2 ? 0 : 11 - soma % 11;
  if (resultado !== Number(digitos.charAt(1))) {
    return false;
  }

  return true;

}
