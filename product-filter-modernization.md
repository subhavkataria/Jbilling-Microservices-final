# jBilling Product Filter System - Modernization Guide

## Overview
The jBilling product filter system uses a three-column layout with category-based navigation and advanced filtering capabilities. This document outlines the current architecture for modernization to modern frameworks.

## Architecture Components

### 1. Data Flow Architecture

```
User Interaction → Controller → FilterService → Database Query → View Update
```

**Key Controllers:**
- `ProductController.groovy` - Main product operations
- `FilterController.groovy` - Filter management

**Key Services:**
- `FilterService.groovy` - Filter state management
- Session-based filter persistence

### 2. UI Layout Structure

```
┌─────────────────┬─────────────────┬─────────────────┐
│   Categories    │    Products     │   Product       │
│   (Column 1)    │   (Column 2)    │   Details       │
│                 │                 │   (Column 3)    │
│  ┌───────────┐  │  ┌───────────┐  │                 │
│  │ Filters   │  │  │ Product   │  │                 │
│  │ Panel     │  │  │ List      │  │                 │
│  └───────────┘  │  └───────────┘  │                 │
└─────────────────┴─────────────────┴─────────────────┘
```

## Filter Types and Implementation

### 1. Category Filters (Primary Navigation)

**Location:** `_categories.gsp`

**Logic:**
```groovy
// Category selection triggers product loading
g:remoteLink action="products" id="${category.id}" 
    before="register(this);" onSuccess="render(data, next);"
```

**Database Query:**
```groovy
def categories = ItemTypeDTO.createCriteria().list() {
    and {
        eq('internal', false)
        or {
            'in'('entity.id', childEntities.id.flatten())
            and {
                eq('global', true)
                eq('entity.id', companyService.getRootCompanyId())
            }
        }
    }
}
```

### 2. Search Filters (Secondary Filtering)

**Available Filters:**

| Filter Type | Template | Field | Description |
|-------------|----------|-------|-------------|
| Description | `_description.gsp` | `description` | Product name/description search |
| Internal Number | `_internalNumber.gsp` | `internalNumber` | Product code search |
| Custom Fields | `_ccf.gsp` | `contact.fields` | Meta field search |
| Decimals | `_decimals.gsp` | `hasDecimals` | Decimal property filter |
| GL Code | `_glCode.gsp` | `glCode` | General ledger code |

### 3. Filter Application Logic

**Filter Processing:**
```groovy
def getProducts(Integer categoryId, filters) {
    ItemDTO.createCriteria().list() {
        filters.each { filter ->
            if (filter.field == 'description') {
                sqlRestriction("""
                    exists (
                        select a.foreign_id from international_description a
                        where a.foreign_id = {alias}.id
                        and a.table_id = (select b.id from jbilling_table b where b.name = ?)
                        and a.language_id = ?
                        and lower(a.content) like ?
                    )
                """, [ServerConstants.TABLE_ITEM, language_id, "%${description}%"])
            }
            else if (filter.field == 'contact.fields') {
                // Custom field search logic
                createAlias("metaFields", "fieldValue")
                eq("type.id", typeId.toInteger())
                // Type-specific value matching
            }
        }
        
        if (categoryId != null) {
            itemTypes { eq('id', categoryId) }
        }
        
        // Company hierarchy filtering
        or {
            'in'('ce.id', childEntities.id.flatten())
            and {
                eq('global', true)
                eq('entity.id', companyService.getRootCompanyId())
            }
        }
    }
}
```

## Session Management

### Filter State Persistence
```groovy
// Session keys for filter storage
def getSessionKey(FilterType type) {
    return "${type.name()}_FILTERS"
}

// Filter retrieval and application
def getFilters(FilterType type, GrailsParameterMap params) {
    def filters = session[key] ?: FilterFactory.getFilters(type)
    
    if (params?.boolean("applyFilter")) {
        filters.each { it.clear() }
        params.filters.each { filterName, filterParams ->
            def filter = filters.find{ it.name == filterName }
            bindData(filter, filterParams, null)
        }
    }
    
    session[key] = filters
    return filters
}
```

## AJAX Update Mechanism

### Column Updates
```javascript
// Category selection updates product list
update="column1"  // Updates product list
update="column2"  // Updates product details

// Filter application
$('#filters-form').submit() // Triggers filter application
```

### Remote Actions
```groovy
// Product loading by category
g:remoteLink action="products" id="${category.id}" update="column1"

// Pagination
util:remotePaginate controller="product" action="${paginateAction}" 
    id="${selectedCategoryId}" update="column1"

// Sorting
g:remoteSort action="${paginateAction}" id="${selectedCategoryId}" 
    sort="id" update="column2"
```

## Company Hierarchy & Security

### Access Control Logic
```groovy
// Root company access
if (isRoot) {
    // Can see all categories and global products
    availableFields.addAll(retrieveAvailableMetaFields(entityId))
} else {
    // Limited to company-specific categories
    availableFields.addAll(retrieveAvailableMetaFields(session['company_id']))
}

// Global vs Company-specific products
or {
    'in'('ce.id', childEntities.id.flatten())  // Company products
    and {
        eq('global', true)                      // Global products
        eq('entity.id', companyService.getRootCompanyId())
    }
}
```

## Modernization Recommendations

### 1. Frontend Architecture
- **Replace:** Grails GSP templates with React/Vue components
- **Replace:** jQuery AJAX with modern HTTP clients (Axios/Fetch)
- **Replace:** Server-side rendering with client-side state management

### 2. Backend API Design
```javascript
// RESTful API endpoints
GET /api/products/categories          // Get categories
GET /api/products?categoryId=123      // Get products by category
POST /api/products/search             // Apply filters
GET /api/products/{id}                // Get product details
```

### 3. State Management
```javascript
// Modern state structure
const productState = {
  categories: [],
  selectedCategory: null,
  products: [],
  selectedProduct: null,
  filters: {
    description: '',
    internalNumber: '',
    customFields: {}
  },
  pagination: {
    page: 1,
    size: 10,
    total: 0
  }
}
```

### 4. Filter Implementation
```javascript
// Client-side filter management
const applyFilters = async (filters) => {
  const response = await api.post('/products/search', {
    categoryId: selectedCategory?.id,
    filters: filters,
    pagination: pagination
  });
  
  setProducts(response.data.products);
  setPagination(response.data.pagination);
};
```

### 5. Component Structure
```
ProductModule/
├── components/
│   ├── CategoryList.jsx
│   ├── ProductList.jsx
│   ├── ProductDetails.jsx
│   └── FilterPanel.jsx
├── hooks/
│   ├── useProducts.js
│   ├── useCategories.js
│   └── useFilters.js
└── services/
    └── productApi.js
```

## Migration Strategy

### Phase 1: API Layer
1. Create REST endpoints maintaining current filter logic
2. Implement session-based authentication
3. Add proper error handling and validation

### Phase 2: Frontend Components
1. Build category navigation component
2. Implement product list with pagination
3. Create filter panel with all current filter types

### Phase 3: State Management
1. Implement client-side state management
2. Add real-time updates
3. Optimize performance with caching

### Phase 4: Enhanced Features
1. Add advanced search capabilities
2. Implement saved filter sets
3. Add export functionality
4. Mobile responsiveness

## Key Considerations

### Performance
- Implement proper indexing for filter queries
- Add pagination and lazy loading
- Cache frequently accessed categories

### Security
- Maintain company hierarchy access controls
- Validate all filter inputs
- Implement proper authentication/authorization

### User Experience
- Preserve current workflow patterns
- Add loading states and error handling
- Implement keyboard shortcuts and accessibility

### Data Integrity
- Maintain referential integrity between categories and products
- Handle concurrent updates properly
- Implement proper transaction management