import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from '../shared/services/api.service';

export interface ViaCep {
  localidade?: string;
  uf?: string;
  logradouro?: string;
  bairro?: string;
  complemento?: string;
  erro?: boolean;
}

export interface Address {
  cep?: string;
  city?: string;
  state?: string;
  address?: string;
  number?: string;
  neighborhood?: string;
  complement?: string;
  readonly formattedAddress?: string;
  readonly formattedCity?: string;
}

export interface CityState {
  id: string;
  state: string;
  city: string;
}

@Injectable({
  providedIn: 'root'
})
export class AddressService {

  constructor(private httpClient: HttpClient, private apiService: ApiService) { }

  public listCitiesByState(state: String): Observable<CityState[]> {
    return this.apiService.get<CityState[]>(`city-state/${state}`);
  }

  public searchAddressByCep(cep: string): Observable<Address> {
    return this.httpClient
      .get<ViaCep>(`https://viacep.com.br/ws/${cep}/json/`)
      .pipe(map(this.viaCepToAddress));
  }

  private viaCepToAddress(viaCep: ViaCep): Address {
    if (viaCep.erro) {
      throw Error('ViaCep error');
    }

    return {
      city: viaCep.localidade,
      state: viaCep.uf,
      address: viaCep.logradouro,
      neighborhood: viaCep.bairro,
    };
  }

  get states() {
    return [
      { value: 'AC', label: 'Acre' },
      { value: 'AL', label: 'Alagoas' },
      { value: 'AP', label: 'Amapá' },
      { value: 'AM', label: 'Amazonas' },
      { value: 'BA', label: 'Bahia' },
      { value: 'CE', label: 'Ceará' },
      { value: 'ES', label: 'Espírito Santo' },
      { value: 'GO', label: 'Goiás' },
      { value: 'MA', label: 'Maranhão' },
      { value: 'MT', label: 'Mato Grosso' },
      { value: 'MS', label: 'Mato Grosso do Sul' },
      { value: 'MG', label: 'Minas Gerais' },
      { value: 'PA', label: 'Pará' },
      { value: 'PB', label: 'Paraíba' },
      { value: 'PR', label: 'Paraná' },
      { value: 'PE', label: 'Pernambuco' },
      { value: 'PI', label: 'Piauí' },
      { value: 'RJ', label: 'Rio de Janeiro' },
      { value: 'RN', label: 'Rio Grande do Norte' },
      { value: 'RS', label: 'Rio Grande do Sul' },
      { value: 'RO', label: 'Rondônia' },
      { value: 'RR', label: 'Roraima' },
      { value: 'SC', label: 'Santa Catarina' },
      { value: 'SP', label: 'São Paulo' },
      { value: 'SE', label: 'Sergipe' },
      { value: 'TO', label: 'Tocantins' },
      { value: 'DF', label: 'Distrito Federal' },
    ];
  }

}
