# Angular Dynamic Translation Architecture

## Data Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                    User Browser                                  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  Product List Component                                   │  │
│  │  products = [{id: 100, internalNumber: "PROD-001"}]      │  │
│  │                                                           │  │
│  │  Template:                                                │  │
│  │  <td>{{ product.id | translate | async }}</td>           │  │
│  └───────────────────────────────────────────────────────────┘  │
│                           │                                      │
│                           ▼                                      │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  TranslatePipe                                            │  │
│  │  transform(100, 1, 'description')                         │  │
│  └───────────────────────────────────────────────────────────┘  │
│                           │                                      │
│                           ▼                                      │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  TranslationService                                       │  │
│  │  - Check cache: "1-100-description-2"                     │  │
│  │  - If miss: HTTP GET to Translation Service               │  │
│  │  - Cache result                                           │  │
│  │  - Return Observable<string>                              │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                           │ HTTP
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│  API Gateway (localhost:8090)                                    │
│  Route: /api/v1/translations/** → Translation Service           │
└─────────────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│  Translation Service (localhost:8086)                            │
│  GET /api/v1/translations?tableId=1&foreignId=100               │
│      &column=description&languageId=2                           │
│                                                                  │
│  Response: "Suscripción Mensual"                                │
└─────────────────────────────────────────────────────────────────┘
```

## Key Benefits

✅ **No Java translation logic** - Product Catalog Service is simpler
✅ **Client-side caching** - Reduces backend load
✅ **Instant language switching** - Better UX
✅ **Separation of concerns** - Translation is UI responsibility
✅ **Scalable** - Translation Service can be scaled independently

## Product Catalog Service Response

```json
[
  {
    "id": 100,
    "internalNumber": "PROD-001",
    "price": 29.99,
    "deleted": false
  }
]
```

**Note:** No `name` or `description` field - Angular fetches it dynamically.

## Angular Translation Request

```
GET http://localhost:8090/api/v1/translations?tableId=1&foreignId=100&column=description&languageId=2

Response: "Suscripción Mensual"
```

## Language Switching

```typescript
// User clicks Spanish button
changeLanguage(2);

// TranslationService clears cache
this.cache.clear();

// All translate pipes re-fetch with new language
// UI updates automatically via async pipe
```
