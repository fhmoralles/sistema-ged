import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class PasswordGeneratorService {

  private readonly LOWER_ALPHA = 'abcdefghijklmnopqrstuvwxyz';
  private readonly UPPER_ALPHA = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
  private readonly DIGITS = '0123456789';
  private readonly SPECIAL = '!@#$%^&()_+~`|}{[]:;?><,./-=';

  constructor() {}

  public getRandomCharFromString(string: string) {
    return string.charAt(Math.floor(Math.random() * string.length));
  }

  public generateRandomPasswordByLength(length: number) {
    const options = [
      this.LOWER_ALPHA,
      this.UPPER_ALPHA,
      this.DIGITS,
      this.SPECIAL,
    ];

    let randomPassword = options.map(this.getRandomCharFromString).join('');

    for (let i = randomPassword.length; i <= length; i++) {
      randomPassword += this.getRandomCharFromString(options.join(''));
    }

    return randomPassword;
  }

}
