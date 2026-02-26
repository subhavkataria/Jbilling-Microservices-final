import { Component, OnInit, OnDestroy } from '@angular/core';
import { ProductService, Product, Category } from '../services/product.service';
import { TranslationService } from '../services/translation.service';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css']
})
export class ProductListComponent implements OnInit, OnDestroy {
  products: Product[] = [];
  filteredProducts: Product[] = [];
  productTranslations = new Map<number, string>();
  selectedProduct: Product | null = null;
  sortField: string = 'description';
  sortDirection: 'asc' | 'desc' = 'asc';
  
  // Category view state
  showCategoryView = false;
  categories: Category[] = [];
  selectedCategory: Category | null = null;
  selectedProductPrices: any[] = [];
  selectedProductCategories: Category[] = [];
  selectedProductDependencies: any[] = [];
  availableMetaFields: any[] = [];
  entityId = 1;
  
  // Dynamic filter system
  allFilters = [
    { name: 'id', label: 'ID', type: 'text', showLabel: true, labelText: 'ID', visible: true, expanded: true },
    { name: 'description', label: 'DESCRIPTION', type: 'text', showLabel: false, visible: false, expanded: true },
    { name: 'global', label: 'GLOBAL', type: 'select', labelText: 'Status', placeholder: '--', 
      options: [{value: 'true', label: 'Yes'}, {value: 'false', label: 'No'}], visible: true, expanded: true },
    { name: 'productNumber', label: 'PRODUCT CODE', type: 'text', showLabel: true, labelText: 'Code', visible: true, expanded: true },
    { name: 'pricingRate', label: 'PRICING RATE', type: 'range', showLabel: true, labelText: 'Between', labelText2: 'And', visible: true, expanded: true },
    { name: 'company', label: 'COMPANY', type: 'text', showLabel: true, labelText: 'Company', visible: true, expanded: true },
    { name: 'glCode', label: 'GL CODE', type: 'text', showLabel: true, labelText: 'Code', visible: false, expanded: false },
    { name: 'hasDecimals', label: 'HAS DECIMALS', type: 'select', labelText: 'Decimals', placeholder: '--',
      options: [{value: '0', label: 'No'}, {value: '1', label: 'Yes'}], visible: false, expanded: false },
    { name: 'percentage', label: 'PERCENTAGE', type: 'text', showLabel: true, labelText: 'Percentage', visible: false, expanded: false },
    { name: 'customField', label: 'CUSTOM FIELD', type: 'customField', visible: false, expanded: false }
  ];
  
  activeFilters: any[] = [];
  filterValues: any = {};
  showAddFiltersDropdown = false;
  
  // Make Math available in template
  Math = Math;
  
  // Pagination for products
  productPage = 0;
  productPageSize = 10;
  productTotalCount = 0;
  productPageSizes = [10, 20, 50];
  
  // Recent items
  recentItems: {id: number, name: string}[] = [];

  constructor(
    private productService: ProductService,
    private translationService: TranslationService,
    private router: Router
  ) {
    if (typeof document !== 'undefined') {
      document.addEventListener('click', this.onDocumentClick.bind(this));
    }
  }

  ngOnInit() {
    this.loadProducts();
    this.loadMetaFields();
    this.initializeFilters();
    this.loadRecentItems();
  }

  ngOnDestroy() {
    if (typeof document !== 'undefined') {
      document.removeEventListener('click', this.onDocumentClick.bind(this));
    }
  }

  onDocumentClick(event: MouseEvent) {
    const target = event.target as HTMLElement;
    if (!target.closest('.dropdown')) {
      this.showAddFiltersDropdown = false;
    }
  }

  initializeFilters() {
    this.activeFilters = this.allFilters.filter(f => f.visible);
    this.activeFilters.forEach(filter => {
      if (filter.name === 'customField') {
        this.filterValues.customFieldId = '';
        this.filterValues.customFieldValue = '';
      } else if (filter.type === 'range') {
        this.filterValues[filter.name + 'From'] = '';
        this.filterValues[filter.name + 'To'] = '';
      } else {
        this.filterValues[filter.name] = '';
      }
    });
  }

  get availableFiltersToAdd() {
    return this.allFilters.filter(f => !f.visible);
  }

  addFilter(filterName: string) {
    const filter = this.allFilters.find(f => f.name === filterName);
    if (filter && !filter.visible) {
      filter.visible = true;
      this.activeFilters.push(filter);
      if (filterName === 'customField') {
        this.filterValues.customFieldId = '';
        this.filterValues.customFieldValue = '';
      } else if (filter.type === 'range') {
        this.filterValues[filterName + 'From'] = '';
        this.filterValues[filterName + 'To'] = '';
      } else {
        this.filterValues[filterName] = '';
      }
    }
    this.showAddFiltersDropdown = false;
  }

  toggleAddFiltersDropdown() {
    this.showAddFiltersDropdown = !this.showAddFiltersDropdown;
  }

  removeFilter(filterName: string) {
    const filter = this.allFilters.find(f => f.name === filterName);
    if (filter) {
      filter.visible = false;
      this.activeFilters = this.activeFilters.filter(f => f.name !== filterName);
      if (filterName === 'customField') {
        delete this.filterValues.customFieldId;
        delete this.filterValues.customFieldValue;
      } else if (filter.type === 'range') {
        delete this.filterValues[filterName + 'From'];
        delete this.filterValues[filterName + 'To'];
      } else {
        delete this.filterValues[filterName];
      }
      this.applyFilters();
    }
  }

  isFilterActive(filter: any): boolean {
    if (filter.name === 'customField') {
      return !!(this.filterValues.customFieldId && this.filterValues.customFieldValue);
    }
    if (filter.type === 'range') {
      return !!(this.filterValues[filter.name + 'From'] || this.filterValues[filter.name + 'To']);
    }
    return !!this.filterValues[filter.name];
  }

  toggleFilter(filter: any) {
    // Toggle expanded state for accordion
    filter.expanded = !filter.expanded;
  }

  onFilterChange() {
    // Auto-apply filters on change (optional, can be removed if only manual apply is desired)
  }

  loadProducts() {
    this.productService.getAllProducts().subscribe(
      data => {
        this.products = data;
        this.filteredProducts = data;
        this.productTotalCount = data.length;
        this.loadProductTranslations(data);
      },
      error => console.error('Error loading products', error)
    );
  }

  loadProductTranslations(products: Product[]) {
    const translationRequests = products.map(product => 
      this.translationService.getTranslation(14, product.id!, 'description',1)
    );
    
    forkJoin(translationRequests).subscribe(
      translations => {
        products.forEach((product, index) => {
          if (translations[index]) {
            this.productTranslations.set(product.id!, translations[index]);
          }
        });
      },
      error => console.error('Error loading translations', error)
    );
  }

  loadMetaFields() {
    this.productService.getMetaFields(this.entityId).subscribe(
      data => this.availableMetaFields = data,
      error => console.error('Error loading meta fields', error)
    );
  }

  selectProduct(productId: number) {
    // Exit category view when selecting a product
    if (this.showCategoryView) {
      this.showCategoryView = false;
      this.selectedCategory = null;
      this.loadProducts();
    }
    
    this.productService.getProductById(productId).subscribe(
      data => {
        this.selectedProduct = data;
        this.loadProductDetails(productId);
        this.addToRecentItems(productId, this.getProductName(data));
      },
      error => console.error('Error loading product', error)
    );
  }

  loadProductDetails(productId: number) {
    this.productService.getProductPrices(productId).subscribe(
      data => this.selectedProductPrices = data,
      error => console.error('Error loading prices', error)
    );
    
    this.productService.getProductCategories(productId).subscribe(
      data => {
        this.selectedProductCategories = data;
        this.loadCategoryTranslations(data);
      },
      error => console.error('Error loading categories', error)
    );
    
    this.productService.getProductDependencies(productId).subscribe(
      data => this.selectedProductDependencies = data,
      error => console.error('Error loading dependencies', error)
    );
  }

  loadCategoryTranslations(categories: Category[]) {
    categories.forEach(category => {
      if (category.id) {
        this.translationService.getTranslation(6, category.id, 'description').subscribe(
          translation => {
            if (translation) {
              category.description = translation;
            }
          }
        );
      }
    });
  }

  deleteProduct(id: number) {
    if (confirm('Are you sure you want to delete this product?')) {
      this.productService.deleteProduct(id).subscribe(
        () => {
          this.selectedProduct = null;
          this.selectedProductPrices = [];
          this.selectedProductCategories = [];
          this.selectedProductDependencies = [];
          this.loadProducts();
        },
        error => console.error('Error deleting product', error)
      );
    }
  }
  
  copyProduct(id: number) {
    if (confirm('Are you sure you want to copy this product?')) {
      this.productService.copyProduct(id).subscribe(
        (copiedProduct) => {
          this.loadProducts();
          if (copiedProduct.id) {
            this.selectProduct(copiedProduct.id);
          }
        },
        error => console.error('Error copying product', error)
      );
    }
  }
  
  createProduct() {
    this.router.navigate(['/products/new']);
  }
  
  editProduct(id: number) {
    this.router.navigate(['/products/edit', id]);
  }
  
  showAllProducts() {
    this.clearFilters();
    this.showCategoryView = false;
    this.selectedCategory = null;
    this.selectedProduct = null;
    this.loadProducts();
  }
  
  // Filter methods
  applyFilters() {
    const filterParams: any = {};
    
    if (this.filterValues.description) filterParams.description = this.filterValues.description;
    if (this.filterValues.global) filterParams.global = this.filterValues.global === 'true';
    if (this.filterValues.productNumber) filterParams.internalNumber = this.filterValues.productNumber;
    if (this.filterValues.glCode) filterParams.glCode = this.filterValues.glCode;
    if (this.filterValues.hasDecimals) filterParams.hasDecimals = parseInt(this.filterValues.hasDecimals);
    if (this.filterValues.pricingRate) filterParams.pricingRate = this.filterValues.pricingRate;
    if (this.filterValues.company) filterParams.company = this.filterValues.company;
    if (this.filterValues.customFieldId && this.filterValues.customFieldValue) {
      filterParams.customField = {
        fieldId: this.filterValues.customFieldId,
        value: this.filterValues.customFieldValue
      };
    }
    
    if (Object.keys(filterParams).length === 0) {
      this.filteredProducts = this.products;
      this.productTotalCount = this.products.length;
      this.productPage = 0;
      return;
    }
    
    this.productService.searchProducts(filterParams).subscribe(
      data => {
        this.filteredProducts = data;
        this.productTotalCount = data.length;
        this.productPage = 0;
      },
      error => {
        console.error('Error applying filters', error);
        this.clientSideFilter();
      }
    );
  }
  
  clientSideFilter() {
    this.filteredProducts = this.products.filter(product => {
      return (
        (!this.filterValues.description || 
         product.description?.toLowerCase().includes(this.filterValues.description.toLowerCase())) &&
        (!this.filterValues.global || 
         product.global?.toString() === this.filterValues.global) &&
        (!this.filterValues.productNumber || 
         product.internalNumber?.toLowerCase().includes(this.filterValues.productNumber.toLowerCase())) &&
        (!this.filterValues.glCode || 
         product.glCode?.toLowerCase().includes(this.filterValues.glCode.toLowerCase())) &&
        (!this.filterValues.hasDecimals || 
         product.hasDecimals?.toString() === this.filterValues.hasDecimals)
      );
    });
    this.productTotalCount = this.filteredProducts.length;
    this.productPage = 0;
  }
  
  clearFilters() {
    this.filterValues = {};
    this.activeFilters.forEach(filter => {
      if (filter.name === 'customField') {
        this.filterValues.customFieldId = '';
        this.filterValues.customFieldValue = '';
      } else {
        this.filterValues[filter.name] = '';
      }
    });
    this.applyFilters();
  }
  
  getAvailabilityText(product: Product): string {
    if (product.companyName) {
      return product.companyName;
    }
    return product.global ? 'Global' : 'Company';
  }
  
  getProductName(product: Product): string {
    const translation = this.productTranslations.get(product.id!);
    return translation || product.description || product.internalNumber || 'Unnamed Product';
  }
  
  // Product pagination
  get paginatedProducts(): Product[] {
    const start = this.productPage * this.productPageSize;
    return this.filteredProducts.slice(start, start + this.productPageSize);
  }
  
  get productTotalPages(): number {
    return Math.ceil(this.productTotalCount / this.productPageSize);
  }
  
  changeProductPageSize(size: number) {
    this.productPageSize = size;
    this.productPage = 0;
  }
  
  nextProductPage() {
    if (this.productPage < this.productTotalPages - 1) {
      this.productPage++;
    }
  }
  
  prevProductPage() {
    if (this.productPage > 0) {
      this.productPage--;
    }
  }

  downloadCSV() {
    const headers = ['Product Name', 'Available To', 'Product Number'];
    const rows = this.filteredProducts.map(p => [
      this.getProductName(p),
      this.getAvailabilityText(p),
      p.internalNumber
    ]);
    
    let csv = headers.join(',') + '\n';
    rows.forEach(row => {
      csv += row.map(cell => `"${cell}"`).join(',') + '\n';
    });
    
    const blob = new Blob([csv], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'products.csv';
    a.click();
    window.URL.revokeObjectURL(url);
  }

  sortBy(field: string) {
    if (this.sortField === field) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDirection = 'asc';
    }
    this.applySorting();
  }

  applySorting() {
    this.filteredProducts.sort((a, b) => {
      let aVal: any, bVal: any;
      
      if (this.sortField === 'description') {
        aVal = this.getProductName(a);
        bVal = this.getProductName(b);
      } else if (this.sortField === 'availableTo') {
        aVal = this.getAvailabilityText(a);
        bVal = this.getAvailabilityText(b);
      } else if (this.sortField === 'internalNumber') {
        aVal = a.internalNumber;
        bVal = b.internalNumber;
      }
      
      if (aVal < bVal) return this.sortDirection === 'asc' ? -1 : 1;
      if (aVal > bVal) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  getSortIcon(field: string): string {
    if (this.sortField !== field) return '▲';
    return this.sortDirection === 'asc' ? '▲' : '▼';
  }

  onPageChange(page: number) {
    this.productPage = page;
  }

  getPageNumbers(): number[] {
    const pages: number[] = [];
    const maxPages = 5;
    let startPage = Math.max(0, this.productPage - 2);
    let endPage = Math.min(this.productTotalPages - 1, startPage + maxPages - 1);
    
    if (endPage - startPage < maxPages - 1) {
      startPage = Math.max(0, endPage - maxPages + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i + 1);
    }
    return pages;
  }

  navigateToCategory(categoryId: number | undefined) {
    if (!categoryId) return;
    
    // Switch to category view
    this.showCategoryView = true;
    this.selectedProduct = null;
    this.selectedProductCategories = [];
    this.selectedProductPrices = [];
    this.selectedProductDependencies = [];
    
    // Load all categories
    this.productService.getAllCategories(this.entityId).subscribe(
      data => {
        this.categories = data;
        // Select the clicked category
        this.selectedCategory = data.find(c => c.id === categoryId) || null;
        // Load products for this category
        if (categoryId) {
          this.loadProductsByCategory(categoryId);
        }
      },
      error => console.error('Error loading categories', error)
    );
  }
  
  loadProductsByCategory(categoryId: number) {
    this.productService.getProductsByType(categoryId).subscribe(
      data => {
        this.products = data;
        this.filteredProducts = data;
        this.productTotalCount = data.length;
        this.productPage = 0;
        this.loadProductTranslations(data);
      },
      error => console.error('Error loading products by category', error)
    );
  }
  
  selectCategory(category: Category) {
    this.selectedCategory = category;
    if (category.id) {
      this.loadProductsByCategory(category.id);
    }
  }
  
  backToProducts() {
    this.showCategoryView = false;
    this.selectedCategory = null;
    this.loadProducts();
  }
  
  // Save/Load filters
  saveFilters() {
    const filterSet = {
      name: prompt('Enter a name for this filter set:'),
      filters: this.activeFilters.map(f => ({
        name: f.name,
        visible: f.visible
      })),
      values: this.filterValues
    };
    
    if (filterSet.name) {
      const saved = JSON.parse(localStorage.getItem('productFilterSets') || '[]');
      saved.push(filterSet);
      localStorage.setItem('productFilterSets', JSON.stringify(saved));
      alert('Filter set saved successfully!');
    }
  }
  
  loadFilters() {
    const saved = JSON.parse(localStorage.getItem('productFilterSets') || '[]');
    if (saved.length === 0) {
      alert('No saved filter sets found.');
      return;
    }
    
    const names = saved.map((s: any, i: number) => `${i + 1}. ${s.name}`).join('\n');
    const choice = prompt(`Select a filter set to load:\n${names}\n\nEnter the number:`);
    
    if (choice) {
      const index = parseInt(choice) - 1;
      if (index >= 0 && index < saved.length) {
        const filterSet = saved[index];
        
        // Reset all filters to hidden
        this.allFilters.forEach(f => f.visible = false);
        
        // Show saved filters
        filterSet.filters.forEach((sf: any) => {
          const filter = this.allFilters.find(f => f.name === sf.name);
          if (filter) {
            filter.visible = true;
          }
        });
        
        this.activeFilters = this.allFilters.filter(f => f.visible);
        this.filterValues = filterSet.values;
        this.applyFilters();
        alert('Filter set loaded successfully!');
      }
    }
  }
  
  // Recent items
  loadRecentItems() {
    const saved = localStorage.getItem('recentProducts');
    if (saved) {
      this.recentItems = JSON.parse(saved);
    }
  }
  
  addToRecentItems(id: number, name: string) {
    this.recentItems = this.recentItems.filter(item => item.id !== id);
    this.recentItems.unshift({id, name});
    if (this.recentItems.length > 5) {
      this.recentItems = this.recentItems.slice(0, 5);
    }
    localStorage.setItem('recentProducts', JSON.stringify(this.recentItems));
  }
}