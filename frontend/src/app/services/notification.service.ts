import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Notification {
  id?: number;
  typeId?: number;
  typeName?: string;
  entityId?: number;
  languageId?: number;
  recipient: string;
  subject: string;
  body: string;
  parameters?: { [key: string]: any };
  mediumType?: string;
  type?: string;
  status?: string;
  sentDate?: Date;
}

export interface NotificationTemplate {
  id?: number;
  typeId: number;
  entityId: number;
  languageId: number;
  useFlag: number;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private apiUrl = `${environment.apiUrl}/notifications`;

  constructor(private http: HttpClient) {}

  getAllNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiUrl}`);
  }

  getNotification(id: number): Observable<Notification> {
    return this.http.get<Notification>(`${this.apiUrl}/${id}`);
  }

  deleteNotification(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  sendNotification(notification: Notification): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/send`, notification);
  }

  getTemplates(entityId: number): Observable<NotificationTemplate[]> {
    return this.http.get<NotificationTemplate[]>(`${this.apiUrl}/templates/${entityId}`);
  }

  createTemplate(template: NotificationTemplate): Observable<NotificationTemplate> {
    return this.http.post<NotificationTemplate>(`${this.apiUrl}/templates`, template);
  }

  updateTemplate(id: number, template: NotificationTemplate): Observable<NotificationTemplate> {
    return this.http.put<NotificationTemplate>(`${this.apiUrl}/templates/${id}`, template);
  }
}
