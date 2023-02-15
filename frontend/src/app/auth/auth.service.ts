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
  clientsId?: number[];
}

export interface LoginParams {
  login: string;
  password: string;
  library: string;
  document: string;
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

  public get menuLibraryName(): string | null {
    return localStorage.getItem("library");
  }

  public get menuDocumentsClientName(): string | null {
    return localStorage.getItem("document-client");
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

  public login(params: LoginParams): Observable<AuthenticatedUser> {
    return this.apiService.post<AuthenticatedUser>('auth/login', params)
      .pipe(
        tap(user => {
          this.saveUserToLocalStorage(user);
          this.currentUserSubject.next(user);
          localStorage.setItem("library", params.library ? params.library : "Biblioteca");
          localStorage.setItem("document-client", params.document ? params.document : "Documentos");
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
