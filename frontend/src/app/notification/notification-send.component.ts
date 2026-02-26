import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { Notification, NotificationService } from '../services/notification.service';

@Component({
  selector: 'app-notification-send',
  templateUrl: './notification-send.component.html',
  styleUrls: ['./notification-send.component.css']
})
export class NotificationSendComponent {
  notification: Notification = {
    recipient: '',
    subject: '',
    body: '',
    type: 'EMAIL',
    status: 'PENDING'
  };
  loading = false;
  error: string | null = null;
  success: string | null = null;

  constructor(
    private notificationService: NotificationService,
    private router: Router
  ) {}

  send(): void {
    this.loading = true;
    this.error = null;
    this.success = null;

    this.notificationService.sendNotification(this.notification).subscribe({
      next: (response) => {
        this.success = 'Notification sent successfully';
        this.loading = false;
        setTimeout(() => this.router.navigate(['/notifications']), 2000);
      },
      error: (err) => {
        this.error = `Failed to send notification: ${err.message}`;
        this.loading = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/notifications']);
  }
}
