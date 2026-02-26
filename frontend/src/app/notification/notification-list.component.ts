import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Notification, NotificationService } from '../services/notification.service';

@Component({
  selector: 'app-notification-list',
  templateUrl: './notification-list.component.html',
  styleUrls: ['./notification-list.component.css']
})
export class NotificationListComponent implements OnInit {
  notifications: Notification[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private notificationService: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.loading = true;
    this.error = null;
    this.notificationService.getAllNotifications().subscribe({
      next: (data) => {
        this.notifications = data || [];
        this.loading = false;
      },
      error: (err) => {
        this.error = `Failed to load notifications: ${err.message}`;
        this.loading = false;
      }
    });
  }

  viewNotification(id: number): void {
    this.router.navigate(['/notifications', id]);
  }

  sendNotification(): void {
    this.router.navigate(['/notifications/send']);
  }

  deleteNotification(id: number): void {
    if (confirm('Are you sure you want to delete this notification?')) {
      this.notificationService.deleteNotification(id).subscribe({
        next: () => this.loadNotifications(),
        error: (err) => this.error = 'Failed to delete notification'
      });
    }
  }
}
