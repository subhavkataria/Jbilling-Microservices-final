import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Product {
  id?: number;
  internalNumber: string;
  description?: string;
  entityId: number;
  hasDecimals: number;
  percentage: boolean;
  priceManual: number;
  glCode: string;
  standardAvailability: boolean;
  assetManagementEnabled: number;
  global: boolean;
  standardPartnerPercentage: number;
  masterPartnerPercentage?: number;
  activeSince?: string;
  activeUntil?: string;
  reservationDuration?: number;
  categoryIds?: number[];
  deleted?: number;
  companyName?: string;
}

export interface Category {
  id?: number;
  entityId: number;
  description: string;
  orderLineTypeId: number;
  internal: boolean;
  global: boolean;
  allowAssetManagement: boolean;
  assetIdentifierLabel?: string;
  onePerOrder: boolean;
  onePerCustomer: boolean;
  parentId?: number;
}

export interface ProductCategory {
  id?: number;
  description: string;
  orderLineTypeId: number;
  parentItemTypeId?: number | null;
  global: boolean;
  entities: number[];
  onePerOrder: boolean;
  onePerCustomer: boolean;
  allowAssetManagement: boolean;
  assetIdentifierLabel?: string;
}

export interface ItemPrice {
  id?: number;
  itemId: number;
  currencyId: number;
  price: number;
  precedence: number;
}

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private apiUrl = 'http://localhost:8082/api/v1/products';

  constructor(private http: HttpClient) {}

  getAllProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.apiUrl);
  }

  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/${id}`);
  }

  createProduct(product: Product): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, product);
  }

  updateProduct(id: number, product: Product): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, product);
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getProductPrices(id: number): Observable<ItemPrice[]> {
    return this.http.get<ItemPrice[]>(`${this.apiUrl}/${id}/prices`);
  }

  getProductCategories(id: number): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/${id}/categories`);
  }

  getProductDependencies(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${id}/dependencies`);
  }

  getAllCategories(entityId: number): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/categories?entityId=${entityId}`);
  }

  getRootCategories(entityId: number): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/categories/root?entityId=${entityId}`);
  }

  createCategory(category: ProductCategory): Observable<ProductCategory> {
    return this.http.post<ProductCategory>(`${this.apiUrl}/categories`, category);
  }

  getCategories(): Observable<ProductCategory[]> {
    return this.http.get<ProductCategory[]>(`${this.apiUrl}/categories`);
  }

  updateCategory(id: number, category: Category): Observable<Category> {
    return this.http.put<Category>(`${this.apiUrl}/categories/${id}`, category);
  }
  
  getProductsByType(typeId: number): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.apiUrl}/type/${typeId}`);
  }
  
  copyProduct(id: number): Observable<Product> {
    return this.http.post<Product>(`${this.apiUrl}/${id}/copy`, {});
  }
  
  searchProducts(filters: any): Observable<Product[]> {
    return this.http.post<Product[]>(`${this.apiUrl}/search`, filters);
  }

  getMetaFields(entityId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/meta-fields?entityId=${entityId}`);
  }
}
