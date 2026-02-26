import { Component, OnInit, HostListener } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { NavigationService } from './services/navigation.service';
import { filter } from 'rxjs/operators';

interface Tab {
  label: string;
  route: string;
  visible: boolean;
  external?: boolean;
  legacyUrl?: string;
}

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'jBilling';
  companyName = 'Infosys';
  userName = 'Admin';
  legacyBaseUrl = 'http://billing.infosys.com:8080/webdata';
  
  searchQuery = '';
  searchType = 'CUSTOMERS';
  showSearchPopup = false;
  showDropdown = false;
  breadcrumbs: any[] = [];
  
  allTabs: Tab[] = [
    { label: 'Customers', route: '/customers', visible: true },
    { label: 'Agents', route: '/agents', visible: true, external: true, legacyUrl: '/partner/list' },
    { label: 'Invoices', route: '/invoices', visible: true, external: true, legacyUrl: '/invoice/list' },
    { label: 'Payments', route: '/payments', visible: true, external: true, legacyUrl: '/payment/list' },
    { label: 'Orders', route: '/orders', visible: true, external: true, legacyUrl: '/order/list' },  
    { label: 'Billing', route: '/billing', visible: true, external: true, legacyUrl: '/billing/list' },
    { label: 'Mediation', route: '/mediation', visible: true },
    { label: 'Products', route: '/products', visible: true },
    { label: 'Plans', route: '/plans', visible: true, external: true, legacyUrl: '/plan/list' },
    { label: 'Discounts', route: '/discounts', visible: true, external: true, legacyUrl: '/discount/list' },
    { label: 'Reports', route: '/reports', visible: true, external: true, legacyUrl: '/report/list' },
    
    
    { label: 'Configuration', route: '/config', visible: true, external: true, legacyUrl: '/config/index' }
  ];
  
  visibleTabs: Tab[] = [];
  hiddenTabs: Tab[] = [];

  constructor(
    private router: Router,
    private navigationService: NavigationService
  ) {}

  ngOnInit(): void {
    this.calculateVisibleTabs();
    this.navigationService.loadBreadcrumbs();
    
    this.navigationService.breadcrumbs$.subscribe(
      breadcrumbs => this.breadcrumbs = breadcrumbs
    );
    
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe((event: any) => {
      const tab = this.allTabs.find(t => event.url.startsWith(t.route));
      if (tab) {
        this.navigationService.addBreadcrumb(tab.label, event.url);
      }
    });
  }

  @HostListener('window:resize')
  onResize(): void {
    this.calculateVisibleTabs();
  }

  calculateVisibleTabs(): void {
    const windowSize = Math.floor(window.innerWidth / 100);
    const maxVisibleTabs = windowSize - 1;
    
    this.visibleTabs = this.allTabs.slice(0, maxVisibleTabs);
    this.hiddenTabs = this.allTabs.slice(maxVisibleTabs);
  }

  isActive(route: string): boolean {
    return this.router.url.startsWith(route);
  }

  toggleSearchPopup(event: Event): void {
    event.preventDefault();
    this.showSearchPopup = !this.showSearchPopup;
  }

  toggleDropdown(event: Event): void {
    event.preventDefault();
    this.showDropdown = !this.showDropdown;
  }

  onSearch(event: Event): void {
    event.preventDefault();
    if (this.searchQuery) {
      const route = this.searchType.toLowerCase();
      const tab = this.allTabs.find(t => t.route === `/${route}`);
      
      if (tab?.external) {
        window.location.href = `${this.legacyBaseUrl}${tab.legacyUrl}?search=${encodeURIComponent(this.searchQuery)}`;
      } else {
        this.router.navigate([`/${route}`], { queryParams: { search: this.searchQuery } });
      }
      this.showSearchPopup = false;
    }
  }
  
  navigateToTab(tab: Tab, event?: Event): void {
    if (event) {
      event.preventDefault();
    }
    
    if (tab.external) {
      window.open(`${this.legacyBaseUrl}${tab.legacyUrl}`, '_blank');
    } else {
      this.router.navigate([tab.route]);
    }
  }
  
  navigateToBreadcrumb(breadcrumb: any): void {
    this.router.navigate([breadcrumb.url]);
  }
}
