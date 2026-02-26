import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ProductService, ProductCategory } from '../services/product.service';

@Component({
  selector: 'app-product-category-add',
  templateUrl: './product-category-add.component.html',
  styleUrls: ['./product-category-add.component.css']
})
export class ProductCategoryAddComponent implements OnInit {
  category: ProductCategory = {
    description: '',
    orderLineTypeId: 1,
    parentItemTypeId: null,
    global: false,
    entities: [],
    onePerOrder: false,
    onePerCustomer: false,
    allowAssetManagement: false
  };

  types = [
    { id: 1, description: 'Items' },
    { id: 2, description: 'Tax' },
    { id: 3, description: 'Penalty' },
    { id: 4, description: 'Discount' },
    { id: 5, description: 'Subscription' }
  ];

  parentCategories: ProductCategory[] = [];
  companies: any[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private productService: ProductService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadParentCategories();
    this.loadCompanies();
  }

  loadParentCategories() {
    this.productService.getCategories().subscribe({
      next: (categories) => {
        this.parentCategories = categories;
      },
      error: (err) => console.error('Error loading categories:', err)
    });
  }

  loadCompanies() {
    // Mock companies - replace with actual API call
    this.companies = [
      { id: 1, description: 'Reseller Organization' },
      { id: 2, description: 'Child Company' },
      { id: 3, description: 'Prancing Pony' }
    ];
  }

  onGlobalChange() {
    if (this.category.global) {
      this.category.entities = [];
    }
  }

  onOnePerOrderChange() {
    if (this.category.onePerOrder) {
      this.category.onePerCustomer = false;
    }
  }

  onOnePerCustomerChange() {
    if (this.category.onePerCustomer) {
      this.category.onePerOrder = false;
    }
  }

  saveCategory() {
    if (!this.category.description?.trim()) {
      this.errorMessage = 'Category name is required';
      return;
    }

    if (!this.category.global && this.category.entities.length === 0) {
      this.errorMessage = 'Please select at least one company';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.productService.createCategory(this.category).subscribe({
      next: (result) => {
        this.router.navigate(['/products']);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Error creating category';
        this.loading = false;
      }
    });
  }

  cancel() {
    this.router.navigate(['/products']);
  }
}
