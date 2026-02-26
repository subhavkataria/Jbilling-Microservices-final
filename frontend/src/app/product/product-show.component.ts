import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductService, Product, Category } from '../services/product.service';

@Component({
  selector: 'app-product-show',
  templateUrl: './product-show.component.html',
  styleUrls: ['./product-show.component.css']
})
export class ProductShowComponent implements OnInit {
  product: Product | null = null;
  prices: any[] = [];
  categories: Category[] = [];
  dependencies: any[] = [];

  constructor(
    private route: ActivatedRoute,
    private productService: ProductService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadProduct(id);
  }

  loadProduct(id: number) {
    this.productService.getProductById(id).subscribe(
      data => {
        this.product = data;
        this.loadProductPrices(id);
        this.loadProductCategories(id);
        this.loadProductDependencies(id);
      },
      error => console.error('Error loading product', error)
    );
  }

  loadProductPrices(id: number) {
    this.productService.getProductPrices(id).subscribe(
      data => this.prices = data,
      error => console.error('Error loading prices', error)
    );
  }

  loadProductCategories(id: number) {
    this.productService.getProductCategories(id).subscribe(
      data => {
        console.log('Categories loaded:', data);
        this.categories = data;
      },
      error => console.error('Error loading categories', error)
    );
  }

  loadProductDependencies(id: number) {
    this.productService.getProductDependencies(id).subscribe(
      data => this.dependencies = data,
      error => console.error('Error loading dependencies', error)
    );
  }

  copyProduct() {
    if (this.product && this.product.id) {
      this.productService.copyProduct(this.product.id).subscribe(
        () => alert('Product copied successfully'),
        error => console.error('Error copying product', error)
      );
    }
  }

  deleteProduct() {
    if (this.product && this.product.id && confirm('Delete this product?')) {
      this.productService.deleteProduct(this.product.id).subscribe(
        () => window.history.back(),
        error => console.error('Error deleting product', error)
      );
    }
  }
}
