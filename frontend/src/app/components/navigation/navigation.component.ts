import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NavigationService, Breadcrumb } from '../../services/navigation.service';

@Component({
  selector: 'app-navigation',
  templateUrl: './navigation.component.html',
  styleUrls: ['./navigation.component.css']
})
export class NavigationComponent implements OnInit {
  breadcrumbs: Breadcrumb[] = [];
  
  tabs = [
    { label: 'Customers', route: '/customers' },
    { label: 'Agents', route: '/agents' },
    { label: 'Invoices', route: '/invoices' },
    { label: 'Payments', route: '/payments' },
    { label: 'Orders', route: '/orders' },
    { label: 'Billing', route: '/billing' },
    { label: 'Mediation', route: '/mediation' },
    { label: 'Reports', route: '/reports' },
    { label: 'Discounts', route: '/discounts' },
    { label: 'Products', route: '/products' }
  ];

  constructor(
    private router: Router,
    private navigationService: NavigationService
  ) {}

  ngOnInit() {
    this.navigationService.breadcrumbs$.subscribe(
      breadcrumbs => this.breadcrumbs = breadcrumbs
    );
    this.navigationService.loadBreadcrumbs();
  }

  isActive(route: string): boolean {
    return this.router.url.startsWith(route);
  }

  navigateTo(breadcrumb: Breadcrumb) {
    this.router.navigate([breadcrumb.url]);
  }
}
