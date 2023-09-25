import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../shared/services/api.service';

export enum NotificatioType {
  SUMMARY = 'SUMMARY',
  UPLOADED = 'UPLOADED'
}

export interface Notification {
  id: number;
  title: string;
  content: string;
  user: string;
  notificationType: NotificatioType;
  notificationDate: Date;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationsService {

  constructor(private apiService: ApiService) { }

  public list(): Observable<Notification[]> {
    return this.apiService.getNotifications<Notification[]>('notification');
  }

  public markAsReadNotification(idNotification: number): Observable<Notification[]> {
    return this.apiService.put<Notification[]>(`notification/read/${idNotification}`);
  }

}
