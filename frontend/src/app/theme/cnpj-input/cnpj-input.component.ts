import { Component, forwardRef, Input, OnInit } from '@angular/core';
import { ControlValueAccessor, UntypedFormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, Validator } from '@angular/forms';

const RADIX = 10;

export function cnpjValid(cnpj: string) {
  // 00.000.000/0000-00
  const formatoCpnjValidoRegex = /^\d{2}[.]?\d{3}[.]?\d{3}[/]?\d{4}[-]?\d{2}$/;

  if (!formatoCpnjValidoRegex.test(cnpj)) {
      return false;
  }

  let rawCnpj: any = cnpj.replace(/[^\d]/g, '');

  const invalidCnpjsRegex = /^(0{14}|1{14}|2{14}|3{14}|4{14}|5{14}|6{14}|7{14}|8{14}|9{14})$/;

  if (!rawCnpj || rawCnpj.length !== 14 || invalidCnpjsRegex.test(rawCnpj)) {
      return false;
  }

  rawCnpj = rawCnpj.split('');

  const b = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];

  let n = 0;
  for (let i = 0; i < 12; i++) {
      n += rawCnpj[i] * b[i + 1];
  }

  n = 11 - (n % 11);
  n = n >= 10 ? 0 : n;

  if (parseInt(rawCnpj[12], RADIX) !== n) {
      return false;
  }

  n = 0;
  for (let i = 0; i <= 12; i++) {
      n += rawCnpj[i] * b[i];
  }

  n = 11 - (n % 11);
  n = n >= 10 ? 0 : n;

  if (parseInt(rawCnpj[13], RADIX) !== n) {
      return false;
  }

  return true;
}

@Component({
  selector: 'app-cnpj-input',
  templateUrl: './cnpj-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => CnpjInputComponent),
      multi: true,
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => CnpjInputComponent),
      multi: true,
    },
  ]
})
export class CnpjInputComponent implements OnInit, ControlValueAccessor, Validator {

  @Input() disabled: boolean;

  cnpjMask = '00.000.000/0000-00';

  value: string;

  onChange = (_: any) => {};
  onTouched = () => {};

  constructor() { }

  ngOnInit(): void {
  }

  updateChanges(value: string) {
    this.onChange(value);
  }

  writeValue(value: string): void {
    this.value = value;
  }

  registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }

  validate({ value }: UntypedFormControl) {
    return cnpjValid(value) ? null : { cnpj: true };
  }

}
