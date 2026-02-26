import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Breadcrumb {
  label: string;
  url: string;
}

@Injectable({
  providedIn: 'root'
})
export class NavigationService {
  private breadcrumbs = new BehaviorSubject<Breadcrumb[]>([]);
  breadcrumbs$ = this.breadcrumbs.asObservable();

  private maxBreadcrumbs = 10;

  addBreadcrumb(label: string, url: string) {
    const current = this.breadcrumbs.value;
    const exists = current.find(b => b.url === url);
    
    if (!exists) {
      const updated = [{ label, url }, ...current].slice(0, this.maxBreadcrumbs);
      this.breadcrumbs.next(updated);
      localStorage.setItem('breadcrumbs', JSON.stringify(updated));
    }
  }

  loadBreadcrumbs() {
    const saved = localStorage.getItem('breadcrumbs');
    if (saved) {
      this.breadcrumbs.next(JSON.parse(saved));
    }
  }

  clearBreadcrumbs() {
    this.breadcrumbs.next([]);
    localStorage.removeItem('breadcrumbs');
  }
}
