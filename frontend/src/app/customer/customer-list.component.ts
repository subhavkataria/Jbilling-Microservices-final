import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Customer, CustomerService, CustomerSearchCriteria } from '../services/customer.service';

// Filter definition interface
interface FilterDef {
  name: string;
  field: string;
  label: string;
  type: 'text' | 'number' | 'date' | 'select' | 'boolean';
  visible: boolean;
  value: any;
  options?: { label: string; value: any }[];
  isDefault?: boolean;
  expanded?: boolean; // Track if filter is expanded
}

@Component({
  selector: 'app-customer-list',
  templateUrl: './customer-list.component.html',
  styleUrls: ['./customer-list.component.css']
})
export class CustomerListComponent implements OnInit {
  customers: Customer[] = [];
  selectedCustomer: Customer | null = null;
  loading = false;
  error: string | null = null;
  
  // Pagination properties
  currentPage = 0;
  pageSize = 10;
  pageSizeOptions = [10, 20, 50, 100];
  totalElements = 0;
  totalPages = 0;
  
  // Available filters - matching legacy jBilling FilterFactory exactly
  availableFilters: FilterDef[] = [
    { name: 'isParent', field: 'customer.isParent', label: 'IS PARENT', type: 'select', visible: true, value: null, isDefault: true, expanded: true,
      options: [
        { label: '--', value: null }
      ]
    },
    { name: 'nextInvoiceDateFrom', field: 'nextInvoiceDate', label: 'NEXT INVOICE DATE', type: 'date', visible: true, value: '', isDefault: false, expanded: true },
    { name: 'parentId', field: 'customer.parent', label: 'IS CHILD', type: 'boolean', visible: true, value: null, isDefault: false, expanded: true,
      options: []
    },
    { name: 'deleted', field: 'deleted', label: 'DELETED', type: 'select', visible: true, value: null, isDefault: false, expanded: true,
      options: [
        { label: '--', value: null },
        { label: 'No', value: 0 },
        { label: 'Yes', value: 1 }
      ]
    },
    { name: 'id', field: 'id', label: 'ID', type: 'number', visible: true, value: null, isDefault: false, expanded: true },
    { name: 'company', field: 'u.company.description', label: 'COMPANY', type: 'text', visible: true, value: '', isDefault: false, expanded: true },
    { name: 'userName', field: 'userName', label: 'LOGIN NAME', type: 'text', visible: true, value: '', isDefault: false, expanded: true },
    { name: 'userStatus', field: 'userStatus', label: 'Status', type: 'select', visible: false, value: null, isDefault: false, expanded: true,
      options: [
        { label: '--', value: null },
        { label: 'Active', value: 1 },
        { label: 'Overdue', value: 2 },
        { label: 'Suspended', value: 5 },
        { label: 'Deleted', value: 8 }
      ]
    },
    { name: 'firstName', field: 'contact.firstName', label: 'First Name', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'lastName', field: 'contact.lastName', label: 'Last Name', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'organizationName', field: 'contact.organizationName', label: 'Organization', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'email', field: 'contact.email', label: 'Email', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'phoneNumber', field: 'contact.phoneNumber', label: 'Phone', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'postalCode', field: 'contact.postalCode', label: 'Postal Code', type: 'text', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'partnerId', field: 'customer.partner.id', label: 'Partner ID', type: 'number', visible: false, value: null, isDefault: false, expanded: true },
    { name: 'createDatetimeFrom', field: 'createDatetime', label: 'Created From', type: 'date', visible: false, value: '', isDefault: false, expanded: true },
    { name: 'createDatetimeTo', field: 'createDatetime', label: 'Created To', type: 'date', visible: false, value: '', isDefault: false, expanded: true }
  ];

  showFilterDropdown = false;
  recentItems: Array<{id: number, name: string, customer: Customer}> = [];
  private readonly MAX_RECENT_ITEMS = 5;
  private readonly RECENT_ITEMS_KEY = 'customer_recent_items';

  constructor(
    private customerService: CustomerService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCustomers();
    this.loadRecentItems();
  }

  get visibleFilters(): FilterDef[] {
    return this.availableFilters.filter(f => f.visible);
  }

  get hiddenFilters(): FilterDef[] {
    const hidden = this.availableFilters.filter(f => !f.visible);
    console.log('Hidden filters count:', hidden.length);
    console.log('Hidden filters:', hidden.map(f => ({ name: f.name, label: f.label, visible: f.visible })));
    return hidden;
  }

  addFilter(filterName: string): void {
    console.log('Adding filter:', filterName);
    const filter = this.availableFilters.find(f => f.name === filterName);
    if (filter) {
      console.log('Filter found, setting visible to true');
      filter.visible = true;
      filter.expanded = true;
    }
    this.showFilterDropdown = false;
  }

  toggleFilterDropdown(): void {
    this.showFilterDropdown = !this.showFilterDropdown;
    console.log('Toggle dropdown:', this.showFilterDropdown, 'Hidden filters:', this.hiddenFilters.length);
  }

  toggleFilter(filter: FilterDef): void {
    filter.expanded = !filter.expanded;
  }

  removeFilter(filterName: string): void {
    console.log('Removing filter:', filterName);
    const filter = this.availableFilters.find(f => f.name === filterName);
    if (filter) {
      console.log('Filter found, setting visible to false');
      filter.visible = false;
      filter.value = filter.type === 'text' ? '' : null;
      this.applyFilters();
    }
  }
  
  canRemoveFilter(filter: FilterDef): boolean {
    return true; // All filters can be removed in legacy jBilling
  }

  isFilterActive(filter: FilterDef): boolean {
    if (filter.type === 'text') {
      return filter.value !== '' && filter.value !== null && filter.value !== undefined;
    }
    if (filter.type === 'boolean') {
      return filter.value === true; // Only active if explicitly true
    }
    // For number and select types, 0 is a valid filter value
    return filter.value !== null && filter.value !== undefined && filter.value !== '';
  }

  loadCustomers(): void {
    this.loading = true;
    this.error = null;
    
    // Build criteria from visible filters with values
    const criteria: any = {};
    this.availableFilters.forEach(filter => {
      if (filter.visible && this.isFilterActive(filter)) {
        criteria[filter.name] = filter.value;
      }
    });
    
    const hasFilters = Object.keys(criteria).length > 0;
    
    const request = hasFilters 
      ? this.customerService.searchCustomers(criteria, this.currentPage, this.pageSize, {
          sort: this.sortField,
          order: this.sortOrder
        })
      : this.customerService.getAllCustomers(this.currentPage, this.pageSize, {
          sort: this.sortField,
          order: this.sortOrder
        });
    
    request.subscribe({
      next: (response) => {
        this.customers = response.content || [];
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
        console.log('Customers loaded:', response);
      },
      error: (err) => {
        console.error('Error loading customers:', err);
        this.error = `Failed to load customers: ${err.status} ${err.statusText || err.message}`;
        this.loading = false;
      }
    });
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.selectedCustomer = null;
    this.loadCustomers();
  }

  changePageSize(size: number): void {
    this.pageSize = size;
    this.currentPage = 0;
    this.selectedCustomer = null;
    this.loadCustomers();
  }

  getStartRecord(): number {
    return this.totalElements === 0 ? 0 : (this.currentPage * this.pageSize) + 1;
  }

  getEndRecord(): number {
    const end = (this.currentPage + 1) * this.pageSize;
    return end > this.totalElements ? this.totalElements : end;
  }

  viewCustomer(id: number | undefined): void {
    if (!id) return;
    console.log('Selecting customer with ID:', id);
    
    // First try to find in local array for immediate display
    const localCustomer = this.customers.find(c => c.id === id);
    if (localCustomer) {
      this.selectedCustomer = localCustomer;
      console.log('Selected customer from local array:', this.selectedCustomer);
    }
    
    // Then try to get full details from API
    this.customerService.getCustomer(id).subscribe({
      next: (customer) => {
        this.selectedCustomer = customer;
        console.log('Selected customer from API:', this.selectedCustomer);
      },
      error: (err) => {
        console.error('Error loading customer details from API:', err);
        // Keep the local customer if API fails
        if (!this.selectedCustomer && localCustomer) {
          this.selectedCustomer = localCustomer;
        }
      }
    });
  }

  editCustomer(id: number): void {
    this.router.navigate(['/customers', id, 'edit']);
  }

  editSelectedCustomer(): void {
    if (this.selectedCustomer?.id) {
      this.editCustomer(this.selectedCustomer.id);
    }
  }

  // Sorting properties
  sortField = 'id';
  sortOrder = 'desc';

  trackByCustomerId(index: number, customer: Customer): number | undefined {
    return customer.id;
  }

  isCustomerSelected(customer: Customer): boolean {
    return this.selectedCustomer?.id === customer.id;
  }

  selectCustomer(customer: Customer): void {
    console.log('Customer clicked:', customer);
    this.selectedCustomer = customer;
    this.addToRecentItems(customer);
  }

  sortBy(field: string): void {
    if (this.sortField === field) {
      this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortOrder = 'asc';
    }
    this.loadCustomers();
  }

  deleteCustomer(id: number): void {
    if (confirm('Are you sure you want to delete this customer?')) {
      this.customerService.deleteCustomer(id).subscribe({
        next: () => this.loadCustomers(),
        error: (err) => this.error = 'Failed to delete customer'
      });
    }
  }

  createCustomer(): void {
    this.router.navigate(['/customers/new']);
  }
  
  applyFilters(): void {
    this.currentPage = 0;
    this.selectedCustomer = null;
    this.loadCustomers();
  }
  
  clearFilters(): void {
    this.availableFilters.forEach(filter => {
      filter.value = filter.type === 'text' ? '' : null;
    });
    this.applyFilters();
  }

  downloadCSV(): void {
    const criteria: any = {};
    this.availableFilters.forEach(filter => {
      if (filter.visible && this.isFilterActive(filter)) {
        criteria[filter.name] = filter.value;
      }
    });

    this.customerService.downloadCustomersCSV(criteria).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        const timestamp = new Date().toISOString().replace(/[:.]/g, '-').substring(0, 19);
        a.download = `customers-${timestamp}.csv`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error('Failed to download CSV:', err);
        this.error = 'Failed to download customer CSV';
      }
    });
  }

  private addToRecentItems(customer: Customer): void {
    const name = customer.contact?.firstName || customer.contact?.lastName 
      ? `${customer.contact?.firstName || ''} ${customer.contact?.lastName || ''}`.trim()
      : customer.username || 'Unknown';
    
    this.recentItems = this.recentItems.filter(item => item.id !== customer.id);
    this.recentItems.unshift({ id: customer.id!, name, customer });
    
    if (this.recentItems.length > this.MAX_RECENT_ITEMS) {
      this.recentItems = this.recentItems.slice(0, this.MAX_RECENT_ITEMS);
    }
    
    this.saveRecentItems();
  }

  private saveRecentItems(): void {
    const items = this.recentItems.map(item => ({
      id: item.id,
      name: item.name,
      customer: item.customer
    }));
    localStorage.setItem(this.RECENT_ITEMS_KEY, JSON.stringify(items));
  }

  private loadRecentItems(): void {
    const stored = localStorage.getItem(this.RECENT_ITEMS_KEY);
    if (stored) {
      this.recentItems = JSON.parse(stored);
    }
  }

  saveFilters(): void {
    const filterName = prompt('Enter a name for this filter set:');
    if (!filterName) return;
    
    const filterSet = {
      name: filterName,
      filters: this.availableFilters.map(f => ({
        name: f.name,
        visible: f.visible,
        value: f.value
      }))
    };
    
    const saved = JSON.parse(localStorage.getItem('customer_filter_sets') || '[]');
    const existing = saved.findIndex((s: any) => s.name === filterName);
    
    if (existing >= 0) {
      if (confirm(`Filter set "${filterName}" already exists. Overwrite?`)) {
        saved[existing] = filterSet;
      } else {
        return;
      }
    } else {
      saved.push(filterSet);
    }
    
    localStorage.setItem('customer_filter_sets', JSON.stringify(saved));
    alert(`Filter set "${filterName}" saved successfully!`);
  }

  loadFilters(): void {
    const saved = JSON.parse(localStorage.getItem('customer_filter_sets') || '[]');
    
    if (saved.length === 0) {
      alert('No saved filter sets found.');
      return;
    }
    
    const names = saved.map((s: any) => s.name).join('\n');
    const filterName = prompt(`Enter filter set name to load:\n\n${names}`);
    
    if (!filterName) return;
    
    const filterSet = saved.find((s: any) => s.name === filterName);
    
    if (!filterSet) {
      alert(`Filter set "${filterName}" not found.`);
      return;
    }
    
    filterSet.filters.forEach((saved: any) => {
      const filter = this.availableFilters.find(f => f.name === saved.name);
      if (filter) {
        filter.visible = saved.visible;
        filter.value = saved.value;
      }
    });
    
    this.applyFilters();
    alert(`Filter set "${filterName}" loaded successfully!`);
  }
}
