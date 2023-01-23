import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { ApiService } from '../shared/services/api.service';

enum Type {
  ADMINISTRADOR = 'ADMINISTRADOR'
}

export interface AuthenticatedUser {
  id: number;
  email: string;
  token: string;
  type: Type;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  readonly currentUserLocalStorageKey = 'currentUser';

  private currentUserSubject: BehaviorSubject<AuthenticatedUser | null>;
  public currentUserObs: Observable<AuthenticatedUser | null>;

  constructor(private apiService: ApiService) {
    const currentUser = this.getCurrentUserFromLocalStorage();
    this.currentUserSubject = new BehaviorSubject<AuthenticatedUser>(currentUser);
    this.currentUserObs = this.currentUserSubject.asObservable();
  }

  public get isLoggedIn(): boolean {
    return this.currentUser != null;
  }

  public get currentUser(): AuthenticatedUser | null {
    return this.currentUserSubject.value;
  }

  private getCurrentUserFromLocalStorage(): any {
    const json = localStorage.getItem(this.currentUserLocalStorageKey);
    return json != null ? JSON.parse(json) : null;
  }


  private saveUserToLocalStorage(user: object): void {
    localStorage.setItem(this.currentUserLocalStorageKey, JSON.stringify(user));
  }

  authenticateWithToken(token: string) {
    return this.apiService.post<AuthenticatedUser>(`auth/authenticate/${token}`)
      .pipe(
        tap(user => {
          this.saveUserToLocalStorage(user);
          this.currentUserSubject.next(user);
        })
      );
  }

  public login(login: string, password: string): Observable<AuthenticatedUser> {

    const payload = {
      login,
      password,
    };

    return this.apiService.post<AuthenticatedUser>('auth/login', payload)
      .pipe(
        tap(user => {
          this.saveUserToLocalStorage(user);
          this.currentUserSubject.next(user);
        })
      );
  }

  public logout(): void {
    localStorage.removeItem(this.currentUserLocalStorageKey);
    this.currentUserSubject.next(null);
  }

  public updatePassword(token: string, newPassword: string): Observable<any> {
    const payload = {
      token,
      newPassword,
    };

    return this.apiService.post('auth/password', payload);
  }

  public requestPasswordReset(login: string): Observable<any> {
    const payload = { login };
    return this.apiService.post('auth/password-reset-request', payload);
  }

  typeIsIn(types: Type[]) {
    return types.includes(this.currentUser!.type);
  }

  public get isAdmin(): boolean {
    return this.currentUser?.type === Type.ADMINISTRADOR;
  }

}
