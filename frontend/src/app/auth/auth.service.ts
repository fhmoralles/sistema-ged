import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { ApiService } from '../shared/services/api.service';
import { Type } from '../user/user.service';

export interface AuthenticatedUser {
  id: number;
  email: string;
  token: string;
  type: Type;
  name: string;
  disallowDownload: boolean;
  clientsId?: number[];
}

export interface LoginParams {
  login: string;
  password: string;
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

  public get menuCollectionName(): string | null {
    return localStorage.getItem("collection");
  }

  private getCurrentUserFromLocalStorage(): any {
    const json = localStorage.getItem(this.currentUserLocalStorageKey);
    return json != null ? JSON.parse(json) : null;
  }


  public saveUserToLocalStorage(user: object): void {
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
        })
      );
  }

  public loginDirectLink(params: LoginParams): Observable<AuthenticatedUser> {
    return this.apiService.post<AuthenticatedUser>('auth/login', params)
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
    return this.currentUser?.type === Type.ADMIN;
  }

  public get isClient(): boolean {
    return this.currentUser?.type === Type.CLIENT;
  }

  public get isFiscal(): boolean {
    return this.currentUser?.type === Type.FISCAL;
  }

  hasRoutePermission(link: string) {
    if (this.hasMenuPermission(link)) {
      return true;
    }
    return false;
  }

  hasMenuPermission(link: string) {
    const menuName = link.replace('/', '');
    //console.log(menuName);

    if (this.currentUser?.type === 'ADMIN') {

      if (menuName.includes('document-client')) {
        return false;
      }

      return true;
    } else if (this.currentUser?.type === 'CLIENT') {
      let menusClient: string[] = ['dashboard', 'document-client', 'direct-link', 'document-link', 'collection', 'library'];
     
      if (menusClient.includes(menuName)) {
        return true;
      }

      return false;
    } else if (this.currentUser?.type === 'TECHNICAL') {
      let menusTechinical: string[] = ['dashboard', 'dashboard2', 'client', 'document', 'direct-link', 'document-link',
      'library', 'collection', 'news', 'report-access'];
     
      if (menusTechinical.includes(menuName)) {
        return true;
      }

      return false;
    } else if (this.currentUser?.type === 'FISCAL') {
      let menusTechinical: string[] = ['dashboard', 'collection'];
     
      if (menusTechinical.includes(menuName)) {
        return true;
      }

      return false;
    }

    return false;
  }

}
