# jBilling Product Catalogue - Complete Documentation

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Data Model](#data-model)
4. [Core Components](#core-components)
5. [Workflow Diagrams](#workflow-diagrams)
6. [Features](#features)
7. [API Integration](#api-integration)

---

## Overview

The Product Catalogue in jBilling is a comprehensive system for managing goods and services that companies sell. It supports:
- Hierarchical product categorization
- Multi-currency pricing
- Multi-tenant/company support
- Asset management
- Product dependencies
- Custom metadata
- Complex pricing models

---

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Product UI   │  │ Category UI  │  │  Asset UI    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                         │
│  ┌──────────────────────────────────────────────────┐       │
│  │         ProductController.groovy                  │       │
│  │  - list()  - editProduct()  - saveProduct()      │       │
│  │  - show()  - deleteProduct() - editCategory()    │       │
│  └──────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                      Service Layer                           │
│  ┌──────────────────────────────────────────────────┐       │
│  │         ProductService.groovy                     │       │
│  │  - getFilteredProducts()                          │       │
│  │  - getItemTypes()                                 │       │
│  │  - getFilteredAssets()                            │       │
│  └──────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                       Domain Layer                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   ItemDTO    │  │ ItemTypeDTO  │  │  AssetDTO    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                      Database Layer                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │    item      │  │  item_type   │  │    asset     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

---

## Data Model

### Core Entity Relationship Diagram

```
┌─────────────────────┐
│    CompanyDTO       │
│  (entity)           │
│─────────────────────│
│ + id: Integer       │
│ + description: Str  │
│ + parent: Company   │
└─────────────────────┘
         │ 1
         │
         │ *
┌─────────────────────┐         *  ┌─────────────────────┐
│   ItemTypeDTO       │◄───────────┤      ItemDTO        │
│  (Category)         │            │    (Product)        │
│─────────────────────│            │─────────────────────│
│ + id: Integer       │            │ + id: Integer       │
│ + description: Str  │            │ + internalNumber    │
│ + orderLineTypeId   │            │ + glCode: String    │
│ + internal: Boolean │            │ + percentage: Decimal│
│ + global: Boolean   │            │ + priceManual: Int  │
│ + allowAssetMgmt    │            │ + deleted: Integer  │
│ + assetIdLabel      │            │ + hasDecimals: Int  │
│ + onePerOrder       │            │ + global: Boolean   │
│ + onePerCustomer    │            │ + assetMgmtEnabled  │
└─────────────────────┘            │ + activeSince: Date │
         │                         │ + activeUntil: Date │
         │ 1                       │ + reservationDuration│
         │                         └─────────────────────┘
         │ *                                │
┌─────────────────────┐                    │ 1
│  AssetStatusDTO     │                    │
│─────────────────────│                    │ *
│ + id: Integer       │            ┌─────────────────────┐
│ + description: Str  │            │   ItemPriceDTO      │
│ + isDefault: Int    │            │─────────────────────│
│ + isAvailable: Int  │            │ + id: Integer       │
│ + isOrderSaved: Int │            │ + price: Decimal    │
│ + deleted: Integer  │            │ + currencyId: Int   │
└─────────────────────┘            │ + precedence: Int   │
                                   └─────────────────────┘
```

### Product Dependencies Model

```
┌─────────────────────┐
│      ItemDTO        │
│    (Product A)      │
└─────────────────────┘
         │ 1
         │
         │ *
┌─────────────────────┐
│ ItemDependencyDTO   │
│─────────────────────│
│ + id: Integer       │
│ + type: Enum        │──┐
│   - ITEM            │  │  Dependency Types:
│   - ITEM_TYPE       │  │  • ITEM: Specific product required
│ + minimum: Integer  │  │  • ITEM_TYPE: Any from category
│ + maximum: Integer  │  │
│ + dependentId: Int  │◄─┘
└─────────────────────┘
         │ *
         │
         │ 1
┌─────────────────────┐
│      ItemDTO        │
│    (Product B)      │
│   OR ItemTypeDTO    │
└─────────────────────┘
```

### Asset Management Model

```
┌─────────────────────┐
│      ItemDTO        │
│  (Product with      │
│   Asset Mgmt)       │
└─────────────────────┘
         │ 1
         │
         │ *
┌─────────────────────┐         1  ┌─────────────────────┐
│     AssetDTO        │────────────┤  AssetStatusDTO     │
│─────────────────────│            │─────────────────────│
│ + id: Integer       │            │ + description       │
│ + identifier: Str   │            │ + isAvailable       │
│ + notes: String     │            │ + isDefault         │
│ + deleted: Integer  │            └─────────────────────┘
│ + global: Boolean   │
│ + group: AssetDTO   │
└─────────────────────┘
         │ *
         │
         │ 1
┌─────────────────────┐
│ MetaFieldValue      │
│─────────────────────│
│ + id: Integer       │
│ + value: Object     │
│ + field: MetaField  │
└─────────────────────┘
```

### Multi-Company Mapping

```
┌─────────────────────┐
│   CompanyDTO        │
│   (Root Company)    │
└─────────────────────┘
         │
         ├──────────────────────────┐
         │                          │
┌─────────────────────┐    ┌─────────────────────┐
│   CompanyDTO        │    │   CompanyDTO        │
│   (Child 1)         │    │   (Child 2)         │
└─────────────────────┘    └─────────────────────┘
         │                          │
         └──────────┬───────────────┘
                    │
         ┌──────────▼──────────┐
         │  item_entity_map    │
         │─────────────────────│
         │ + item_id           │
         │ + entity_id         │
         └─────────────────────┘
                    │
         ┌──────────▼──────────┐
         │      ItemDTO        │
         │  (Shared Product)   │
         │  global = false     │
         └─────────────────────┘
```

---

## Core Components

### 1. ItemTypeDTO (Product Category)

**Purpose**: Organizes products into logical groups

**Key Properties**:
- `description`: Category name
- `orderLineTypeId`: Behavior type (item, subscription, tax, discount)
- `internal`: System-internal vs user-visible
- `global`: Shared across company hierarchy
- `allowAssetManagement`: Enable asset tracking
- `assetMetaFields`: Custom fields for assets
- `assetStatuses`: Asset lifecycle states
- `onePerOrder`: Limit to one per order
- `onePerCustomer`: Limit to one per customer

**Database Table**: `item_type`

### 2. ItemDTO (Product)

**Purpose**: Represents individual products/services

**Key Properties**:
- `internalNumber`: Product code/SKU
- `glCode`: General Ledger code
- `description`: Multi-language name
- `percentage`: For percentage-based items
- `priceManual`: Allow manual price override
- `hasDecimals`: Support fractional quantities
- `deleted`: Soft delete flag
- `global`: Shared across hierarchy
- `assetManagementEnabled`: Track assets
- `activeSince/activeUntil`: Availability dates
- `standardPartnerPercentage`: Commission rate
- `reservationDuration`: Asset reservation time

**Database Table**: `item`

### 3. ItemPriceDTO

**Purpose**: Multi-currency pricing

**Key Properties**:
- `price`: Price amount
- `currencyId`: Currency reference
- `precedence`: Priority order

**Database Table**: `item_price`

### 4. AssetDTO

**Purpose**: Track physical/digital assets

**Key Properties**:
- `identifier`: Unique asset ID
- `notes`: Description
- `assetStatus`: Current state
- `orderLine`: Linked order
- `group`: Parent asset (for grouping)
- `metaFields`: Custom attributes

**Database Table**: `asset`

---

## Workflow Diagrams

### Product Creation Flow

```
┌─────────────┐
│   User      │
└──────┬──────┘
       │
       │ 1. Navigate to Products
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .list()                │
└──────┬──────────────────┘
       │
       │ 2. Display categories
       ▼
┌─────────────────────────┐
│  Select Category        │
│  Click "Add Product"    │
└──────┬──────────────────┘
       │
       │ 3. Load form
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .editProduct()         │
│  - Load categories      │
│  - Load currencies      │
│  - Load meta fields     │
└──────┬──────────────────┘
       │
       │ 4. Fill form
       ▼
┌─────────────────────────┐
│  User enters:           │
│  - Description          │
│  - Product Code         │
│  - Prices               │
│  - Categories           │
│  - Meta Fields          │
│  - Dependencies         │
└──────┬──────────────────┘
       │
       │ 5. Submit
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .saveProduct()         │
│  - Validate data        │
│  - Bind meta fields     │
│  - Bind prices          │
│  - Bind dependencies    │
└──────┬──────────────────┘
       │
       │ 6. Persist
       ▼
┌─────────────────────────┐
│  webServicesSession     │
│  .createItem()          │
└──────┬──────────────────┘
       │
       │ 7. Save to DB
       ▼
┌─────────────────────────┐
│  ItemDTO.save()         │
│  - item table           │
│  - item_type_map        │
│  - item_entity_map      │
│  - item_price           │
│  - meta_field_value     │
└──────┬──────────────────┘
       │
       │ 8. Success
       ▼
┌─────────────────────────┐
│  Redirect to product    │
│  detail page            │
└─────────────────────────┘
```

### Product Listing with Filters

```
┌─────────────┐
│   User      │
└──────┬──────┘
       │
       │ 1. Request product list
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .list()                │
└──────┬──────────────────┘
       │
       │ 2. Get filters
       ▼
┌─────────────────────────┐
│  FilterService          │
│  .getFilters()          │
└──────┬──────────────────┘
       │
       │ 3. Query categories
       ▼
┌─────────────────────────┐
│  getProductCategories() │
│  - Filter by company    │
│  - Include global       │
│  - Apply pagination     │
└──────┬──────────────────┘
       │
       │ 4. Query products
       ▼
┌─────────────────────────┐
│  ProductService         │
│  .getProducts()         │
└──────┬──────────────────┘
       │
       │ 5. Build criteria
       ▼
┌─────────────────────────┐
│  ItemDTO.createCriteria │
│  - Filter by category   │
│  - Filter by company    │
│  - Filter by status     │
│  - Apply search term    │
│  - Check global flag    │
│  - Sort & paginate      │
└──────┬──────────────────┘
       │
       │ 6. Execute query
       ▼
┌─────────────────────────┐
│  Database Query         │
│  SELECT * FROM item     │
│  JOIN item_type_map     │
│  JOIN item_entity_map   │
│  WHERE ...              │
└──────┬──────────────────┘
       │
       │ 7. Return results
       ▼
┌─────────────────────────┐
│  Render view            │
│  - Categories tree      │
│  - Products grid        │
│  - Pagination           │
└─────────────────────────┘
```

### Asset Management Flow

```
┌─────────────┐
│   User      │
└──────┬──────┘
       │
       │ 1. Navigate to product with assets
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .assets()              │
└──────┬──────────────────┘
       │
       │ 2. Load asset list
       ▼
┌─────────────────────────┐
│  ProductService         │
│  .getFilteredAssets()   │
│  - Filter by product    │
│  - Filter by status     │
│  - Filter by meta fields│
│  - Check availability   │
└──────┬──────────────────┘
       │
       │ 3. Display assets
       ▼
┌─────────────────────────┐
│  Asset List View        │
│  - Identifier           │
│  - Status               │
│  - Meta Fields          │
│  - Actions              │
└──────┬──────────────────┘
       │
       │ 4. Create/Edit asset
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .editAsset()           │
│  - Load statuses        │
│  - Load meta fields     │
└──────┬──────────────────┘
       │
       │ 5. Submit asset
       ▼
┌─────────────────────────┐
│  ProductController      │
│  .saveAsset()           │
│  - Validate identifier  │
│  - Bind meta fields     │
│  - Set status           │
└──────┬──────────────────┘
       │
       │ 6. Persist
       ▼
┌─────────────────────────┐
│  webServicesSession     │
│  .createAsset()         │
└──────┬──────────────────┘
       │
       │ 7. Save to DB
       ▼
┌─────────────────────────┐
│  AssetDTO.save()        │
│  - asset table          │
│  - asset_meta_field_map │
└──────┬──────────────────┘
       │
       │ 8. Return to list
       ▼
┌─────────────────────────┐
│  Asset List View        │
└─────────────────────────┘
```

### Multi-Company Product Visibility

```
┌─────────────────────────┐
│  Root Company (ID: 1)   │
│  Products: P1, P2       │
└──────┬──────────────────┘
       │
       ├──────────────────────────┐
       │                          │
┌──────▼──────────┐    ┌──────────▼──────┐
│  Child 1 (ID:2) │    │  Child 2 (ID:3) │
│  Products: P3   │    │  Products: P4   │
└─────────────────┘    └─────────────────┘

Product Visibility Rules:
─────────────────────────

P1 (global=true, entity=1)
├─ Visible to: Company 1, 2, 3
└─ Created by root, shared globally

P2 (global=false, entities=[1,2])
├─ Visible to: Company 1, 2
└─ Explicitly mapped to companies

P3 (global=false, entities=[2])
├─ Visible to: Company 2 only
└─ Child company product

P4 (global=false, entities=[3])
├─ Visible to: Company 3 only
└─ Child company product

Query Logic:
───────────
SELECT * FROM item i
JOIN item_entity_map iem ON i.id = iem.item_id
WHERE (
  iem.entity_id IN (current_company_and_children)
  OR (i.global = true AND i.entity_id = root_company_id)
)
```

---

## Features

### 1. Multi-Currency Pricing

Products support multiple currencies with different prices:

```
Product: "Monthly Subscription"
├─ USD: $99.00
├─ EUR: €89.00
├─ GBP: £79.00
└─ INR: ₹7,500.00
```

**Implementation**: `ItemPriceDTO` linked to `ItemDTO`

### 2. Product Dependencies

Define relationships between products:

```
Product A: "Web Hosting"
├─ Requires: Domain Name (min: 1, max: 1)
├─ Optional: SSL Certificate (min: 0, max: 1)
└─ Optional: Email Accounts (min: 0, max: 10)
```

**Types**:
- **ITEM**: Specific product required
- **ITEM_TYPE**: Any product from category

**Implementation**: `ItemDependencyDTO`

### 3. Asset Management

Track physical or digital assets:

```
Product: "iPhone 15 Pro"
├─ Asset 1: IMEI-123456 (Available)
├─ Asset 2: IMEI-789012 (Reserved)
├─ Asset 3: IMEI-345678 (In Use)
└─ Asset 4: IMEI-901234 (Maintenance)
```

**Features**:
- Asset statuses (Available, Reserved, In-Use, etc.)
- Asset meta fields (Serial number, warranty, etc.)
- Asset groups (bundle multiple assets)
- Reservation system (temporary holds)
- Batch import via CSV

### 4. Meta Fields

Custom attributes for products and assets:

```
Product Meta Fields:
├─ Manufacturer: String
├─ Model Number: String
├─ Weight: Decimal
├─ Color: Enumeration
└─ Release Date: Date

Asset Meta Fields:
├─ Serial Number: String
├─ Warranty Expiry: Date
├─ Location: String
└─ Condition: Enumeration
```

### 5. Product Availability

Control when products are available:

```
Product: "Summer Special"
├─ Active Since: 2024-06-01
├─ Active Until: 2024-08-31
└─ Account Types: [Premium, Enterprise]
```

### 6. Percentage-Based Products

For taxes, discounts, and fees:

```
Product: "Sales Tax"
├─ Type: Tax
├─ Percentage: 10%
└─ Applied to: Order total
```

---

## API Integration

### Key Service Methods

#### ProductService

```groovy
// Get filtered products
getFilteredProducts(
    company: CompanyDTO,
    product: ItemDTOEx,
    params: Map,
    accountType: AccountTypeDTO,
    includePlans: Boolean,
    pagination: Boolean
): List<ItemDTO>

// Get item types (categories)
getItemTypes(
    companyId: Integer,
    typeIds: List<Integer>
): List<ItemTypeDTO>

// Get filtered assets
getFilteredAssets(
    companyId: Integer,
    filteredAssetIds: List,
    assetsToInclude: List,
    params: Map,
    available: Boolean
): List<AssetDTO>
```

#### WebServicesSession

```java
// Create product
Integer createItem(ItemDTOEx item)

// Update product
void updateItem(ItemDTOEx item)

// Delete product
void deleteItem(Integer itemId)

// Get product
ItemDTOEx getItem(Integer itemId, Integer userId, Integer entityId)

// Create category
Integer createItemCategory(ItemTypeWS itemType)

// Update category
void updateItemCategory(ItemTypeWS itemType)

// Delete category
void deleteItemCategory(Integer categoryId)

// Create asset
Integer createAsset(AssetWS asset)

// Update asset
void updateAsset(AssetWS asset)

// Delete asset
void deleteAsset(Integer assetId)
```

### Database Tables

#### Core Tables

**item**
- `id`: Primary key
- `entity_id`: Owning company
- `internal_number`: Product code
- `gl_code`: GL code
- `price_manual`: Manual price flag
- `deleted`: Soft delete
- `has_decimals`: Decimal quantity flag
- `global`: Global visibility
- `asset_management_enabled`: Asset tracking
- `active_since`: Start date
- `active_until`: End date
- `standard_partner_percentage`: Commission
- `master_partner_percentage`: Master commission
- `reservation_duration`: Asset reservation time

**item_type**
- `id`: Primary key
- `entity_id`: Owning company
- `description`: Category name
- `order_line_type_id`: Behavior type
- `internal`: Internal flag
- `global`: Global visibility
- `allow_asset_management`: Asset tracking
- `asset_identifier_label`: Asset ID label
- `one_per_order`: Limit flag
- `one_per_customer`: Limit flag
- `parent_id`: Parent category

**item_price**
- `id`: Primary key
- `item_id`: Product reference
- `currency_id`: Currency reference
- `price`: Price amount
- `precedence`: Priority

**asset**
- `id`: Primary key
- `item_id`: Product reference
- `identifier`: Asset ID
- `asset_status_id`: Status reference
- `notes`: Description
- `deleted`: Soft delete
- `global`: Global visibility
- `entity_id`: Owning company
- `order_line_id`: Linked order
- `group_id`: Parent asset

#### Mapping Tables

**item_type_map**
- `item_id`: Product reference
- `type_id`: Category reference

**item_entity_map**
- `item_id`: Product reference
- `entity_id`: Company reference

**item_type_entity_map**
- `item_type_id`: Category reference
- `entity_id`: Company reference

**item_dependency**
- `id`: Primary key
- `item_id`: Product reference
- `dependent_object_id`: Dependent product/category
- `type`: ITEM or ITEM_TYPE
- `minimum`: Min quantity
- `maximum`: Max quantity

---

## Summary

The jBilling Product Catalogue provides:

1. **Flexible Organization**: Hierarchical categories with multi-category products
2. **Multi-Tenancy**: Company hierarchy with global and entity-specific products
3. **Rich Pricing**: Multi-currency, percentage-based, and complex pricing models
4. **Asset Tracking**: Full lifecycle management for physical/digital assets
5. **Extensibility**: Custom meta fields for products, categories, and assets
6. **Dependencies**: Product relationships with quantity constraints
7. **Availability Control**: Date ranges and account type restrictions
8. **Integration Ready**: RESTful APIs and service layer for external systems

This architecture supports complex billing scenarios including subscriptions, usage-based billing, asset management, and multi-tenant operations.
