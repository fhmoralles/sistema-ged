import { Component, forwardRef, Input, OnInit } from '@angular/core';
import { ControlValueAccessor, UntypedFormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, Validator } from '@angular/forms';
import { cpfValidation, validateCPF } from 'src/app/shared/utils/form-validators';

const RADIX = 10;

@Component({
  selector: 'app-cpf-input',
  templateUrl: './cpf-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => CpfInputComponent),
      multi: true,
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => CpfInputComponent),
      multi: true,
    },
  ]
})
export class CpfInputComponent implements OnInit, ControlValueAccessor, Validator {

  @Input() disabled: boolean;

  cpfMask = '000.000.000-00';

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
    return validateCPF(value) ? null : { cpf: true };
  }

}
