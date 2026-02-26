import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Customer {
  id?: number;
  userId?: number;
  username: string;
  company?: string;
  statusId?: number;
  status?: string;
  locked?: boolean;
  createdDate?: string;
  linkedUserCode?: string;
  password?: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  organizationName?: string;
  phoneNumber?: string;
  address1?: string;
  city?: string;
  stateProvince?: string;
  postalCode?: string;
  countryCode?: string;
  partnerId?: number;
  referenceNo?: string;
  notes?: string;
  parentId?: number;
  isParent?: number;
  dynamicBalance?: number;
  creditLimit?: number;
  autoRecharge?: number;
  rechargeThreshold?: number;
  monthlyLimit?: number;
  currentMonthlyAmount?: number;
  nextInvoiceDate?: string;
  lastOrderDate?: string;
  lastInvoicedDate?: string;
  lastPaymentDate?: string;
  billingCycle?: string;
  dueDate?: string;
  latestInvoice?: string;
  totalOwed?: number;
  lifetimeRevenue?: number;
  useParentPricing?: boolean;
  accountTypeId?: number;
  invoiceDesign?: string;
  excludeAging?: number;
  invoiceChild?: number;
  autoPaymentType?: number;
  dueDateUnitId?: number;
  dueDateValue?: number;
  contact?: Contact;
}

export interface Contact {
  id?: number;
  firstName: string;
  lastName: string;
  organizationName?: string;
  address1?: string;
  address2?: string;
  city?: string;
  stateProvince?: string;
  postalCode?: string;
  countryCode?: string;
  email: string;
  phoneNumber?: string;
}

export interface CustomerSearchCriteria {
  // Basic filters - matching legacy jBilling FilterFactory exactly
  id?: number;
  
  // Contact filters - matching legacy contact fields
  firstName?: string;        // contact.firstName
  lastName?: string;         // contact.lastName
  organizationName?: string; // contact.organizationName
  postalCode?: string;       // contact.postalCode
  phoneNumber?: string;      // contact.phoneNumber
  email?: string;            // contact.email
  
  // User filters - matching legacy user fields
  userName?: string;         // userName (login name)
  userStatus?: number;       // userStatus
  languageId?: number;       // language.id
  currencyId?: number;       // currency.id
  deleted?: number;          // deleted (0=active, 1=deleted)
  
  // Customer hierarchy filters - matching legacy hierarchy
  parentId?: number;         // customer.parent (for child filter)
  isParent?: number;         // customer.isParent (1=true, 0=false)
  partnerId?: number;        // customer.partner.id
  
  // Date filters - matching legacy date filters
  createDatetimeFrom?: string;  // createDatetime DATE_BETWEEN
  createDatetimeTo?: string;
  nextInvoiceDateFrom?: string; // customer.nextInvoiceDate DATE_BETWEEN
  nextInvoiceDateTo?: string;
  
  // Company filter - matching legacy company filter
  company?: string;          // u.company.description
  
  // Advanced filters - matching legacy advanced filters
  contactFields?: string;    // contact.fields (CCF)
  accountTypeFields?: string; // accountTypeFields (ATF)
  userCodeIdentifier?: string; // userCodes.userCode.identifier
  hasOrders?: boolean;       // orders IS_NOT_EMPTY
  hasInvoices?: boolean;     // invoices IS_NOT_EMPTY
  hasPayments?: boolean;     // payments IS_NOT_EMPTY
  
  // Financial filters
  creditLimitFrom?: number;
  creditLimitTo?: number;
  balanceFrom?: number;
  balanceTo?: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private apiUrl = `${environment.apiUrl}/customers`;

  constructor(private http: HttpClient) {}

  getAllCustomers(page: number = 0, size: number = 10, params?: any): Observable<PageResponse<Customer>> {
    console.log('Calling API:', this.apiUrl);
    let url = `${this.apiUrl}?page=${page}&size=${size}`;
    if (params?.sort) {
      url += `&sort=${params.sort}&order=${params.order || 'asc'}`;
    }
    return this.http.get<PageResponse<Customer>>(url);
  }

  getCustomer(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.apiUrl}/${id}`);
  }

  createCustomer(customer: Customer): Observable<Customer> {
    return this.http.post<Customer>(this.apiUrl, customer);
  }

  updateCustomer(id: number, customer: Customer): Observable<Customer> {
    return this.http.put<Customer>(`${this.apiUrl}/${id}`, customer);
  }

  deleteCustomer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getSubAccounts(id: number): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.apiUrl}/${id}/subaccounts`);
  }
  
  searchCustomers(criteria: CustomerSearchCriteria, page: number = 0, size: number = 10, params?: any): Observable<PageResponse<Customer>> {
    let url = `${this.apiUrl}/search?page=${page}&size=${size}`;
    if (params?.sort) {
      url += `&sort=${params.sort}&order=${params.order || 'asc'}`;
    }
    
    // Build query params from criteria
    Object.keys(criteria).forEach(key => {
      const value = (criteria as any)[key];
      if (value !== null && value !== undefined && value !== '' && value !== false) {
        url += `&${key}=${encodeURIComponent(value)}`;
      }
    });
    
    return this.http.get<PageResponse<Customer>>(url);
  }

  downloadCustomersCSV(criteria?: CustomerSearchCriteria): Observable<Blob> {
    const url = `${this.apiUrl}/download/csv`;
    return this.http.post(url, criteria || {}, {
      responseType: 'blob'
    });
  }
}
