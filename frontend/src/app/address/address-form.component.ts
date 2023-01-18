import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Address, AddressService } from './address.service';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';

@Component({
  selector: 'app-address-form',
  templateUrl: './address-form.component.html',
})
export class AddressFormComponent extends OnDestroyMixin implements OnInit {

  form: FormGroup;

  loading = false;
  cepMask = '00000-000';

  constructor(
    private fb: FormBuilder,
    private addressService: AddressService
  ) {
    super();
  }

  ngOnInit(): void {
  }

  createFormGroup(address?: Address, required = false) {
    const validators = required ? [Validators.required] : [];

    this.form = this.fb.group({
      cep: [address?.cep, validators],
      city: [address?.city, validators],
      state: [address?.state, validators],
      address: [address?.address, validators],
      number: [address?.number, validators],
      neighborhood: [address?.neighborhood, validators],
      complement: [address?.complement],
    });

    return this.form;
  }

  searchAddress() {
    const cepControl = this.form.controls.cep;

    if (cepControl.invalid) {
      return;
    }

    this.loading = true;
    this.addressService.searchAddressByCep(cepControl.value)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (address) => {
          this.loading = false;

          this.form.setValue({
            ...this.form.value,
            ...address,
          });
        },
        () => {
          this.loading = false;
        }
      );
  }

  get states() {
    return this.addressService.states;
  }

}
