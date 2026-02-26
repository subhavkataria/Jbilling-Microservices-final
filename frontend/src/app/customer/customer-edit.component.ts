import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Customer, CustomerService } from '../services/customer.service';

@Component({
  selector: 'app-customer-edit',
  templateUrl: './customer-edit.component.html',
  styleUrls: ['./customer-edit.component.css']
})
export class CustomerEditComponent implements OnInit {
  customer: Customer = {
    username: '',
    password: '',
    email: '',
    firstName: '',
    lastName: '',
    organizationName: '',
    phoneNumber: '',
    address1: '',
    city: '',
    stateProvince: '',
    postalCode: '',
    countryCode: '',
    creditLimit: 0,
    dynamicBalance: 0,
    autoRecharge: 0,
    rechargeThreshold: 0,
    monthlyLimit: 0,
    parentId: undefined,
    partnerId: undefined,
    accountTypeId: undefined,
    invoiceDesign: ''
  };
  isEdit = false;
  loading = false;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private customerService: CustomerService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    if (id && id !== 'new') {
      this.isEdit = true;
      this.loadCustomer(+id);
    }
  }

  loadCustomer(id: number): void {
    this.loading = true;
    this.customerService.getCustomer(id).subscribe({
      next: (data) => {
        this.customer = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load customer';
        this.loading = false;
      }
    });
  }

  save(): void {
    this.loading = true;
    const operation = this.isEdit
      ? this.customerService.updateCustomer(this.customer.id!, this.customer)
      : this.customerService.createCustomer(this.customer);

    operation.subscribe({
      next: () => {
        this.router.navigate(['/customers']);
      },
      error: (err) => {
        this.error = 'Failed to save customer';
        this.loading = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/customers']);
  }
}
