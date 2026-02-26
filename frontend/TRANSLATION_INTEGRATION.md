# Angular Dynamic Translation Integration

## Overview

Product names are dynamically loaded from the Translation Service in Angular, eliminating server-side translation logic.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│              Angular Frontend                            │
│  ┌──────────────────────────────────────────────────┐   │
│  │  Product List Component                          │   │
│  │  <td>{{ product.id | translate | async }}</td>   │   │
│  └──────────────────────────────────────────────────┘   │
│                      │                                   │
│  ┌──────────────────▼───────────────────────────────┐   │
│  │  TranslatePipe                                   │   │
│  │  - Transforms product ID to translated name     │   │
│  └──────────────────────────────────────────────────┘   │
│                      │                                   │
│  ┌──────────────────▼───────────────────────────────┐   │
│  │  TranslationService                              │   │
│  │  - Caches translations in memory                │   │
│  │  - Manages current language                     │   │
│  └──────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                       │ HTTP
                       ▼
┌─────────────────────────────────────────────────────────┐
│              API Gateway (Port 8090)                     │
└─────────────────────────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│              Translation Service (Port 8086)             │
│  GET /api/v1/translations?tableId=1&foreignId=100       │
│      &column=description&languageId=2                   │
│  Response: "Suscripción Mensual"                        │
└─────────────────────────────────────────────────────────┘
```

## Usage

### 1. In Templates (Recommended)

```html
<!-- Product List -->
<tr *ngFor="let product of products">
  <td>{{ product.id | translate | async }}</td>
  <td>{{ product.internalNumber }}</td>
</tr>

<!-- With custom table/column -->
<div>{{ customerId | translate:2:'description' | async }}</div>
```

### 2. In Components

```typescript
export class ProductDetailComponent {
  productName$: Observable<string>;

  constructor(private translationService: TranslationService) {}

  ngOnInit() {
    this.productName$ = this.translationService.getTranslation(1, this.productId, 'description');
  }
}
```

### 3. Language Switching

```typescript
changeLanguage(languageId: number) {
  this.translationService.setLanguage(languageId);
  // All translations automatically refresh
}
```

## Features

✅ **Client-side translation** - No server-side logic needed  
✅ **Automatic caching** - Reduces API calls  
✅ **Reactive updates** - Language changes refresh UI instantly  
✅ **Async pipe support** - Clean template syntax  
✅ **LocalStorage persistence** - Remembers user language preference  

## API Integration

### TranslationService Methods

```typescript
// Get single translation
getTranslation(tableId: number, foreignId: number, column: string, languageId?: number): Observable<string>

// Get all translations for an entity
getAllTranslations(tableId: number, foreignId: number, column: string): Observable<Map<number, string>>

// Change language
setLanguage(languageId: number): void

// Get current language
getLanguage(): number
```

### TranslatePipe

```typescript
{{ productId | translate }}                    // Uses default table (1) and column ('description')
{{ productId | translate:2 }}                  // Custom table ID
{{ productId | translate:2:'name' }}           // Custom table and column
```

## Backend Changes

Product Catalog Service now returns only product metadata:

```java
@GetMapping
public List<ProductDTO> getProducts() {
    return products.stream()
        .map(p -> ProductDTO.builder()
            .id(p.getId())
            .internalNumber(p.getInternalNumber())
            .price(p.getPrice())
            .build())
        .toList();
}
```

**No translation logic in Java** - Angular handles it dynamically.

## Performance

- **First load**: ~50ms per translation (API call)
- **Cached**: <1ms (in-memory)
- **Language switch**: Instant (cache cleared, new translations loaded)

## Example Flow

1. User opens product list
2. Angular loads products from Product Catalog Service
3. For each product, TranslatePipe calls TranslationService
4. TranslationService checks cache
5. If not cached, fetches from Translation Service API
6. Translation displayed in UI
7. User switches language → cache cleared → new translations loaded

## Configuration

**environment.ts:**
```typescript
export const environment = {
  apiGatewayUrl: 'http://localhost:8090',
  defaultLanguageId: 1
};
```

## Language IDs

| ID | Language |
|----|----------|
| 1  | English  |
| 2  | Spanish  |
| 3  | French   |
| 4  | German   |
