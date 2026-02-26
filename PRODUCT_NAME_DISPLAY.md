# Product Name Display on UI - jBilling

## Overview

Product names in jBilling are displayed using a **multi-language internationalization system** that stores descriptions in the `international_description` table and retrieves them based on the user's session language.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    UI Layer (GSP Views)                      │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  _products.gsp                                        │   │
│  │  ${product.getDescription(session['language_id'])}   │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   Domain Layer (ItemDTO)                     │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  ItemDTO extends AbstractDescription                 │   │
│  │  - getDescription(languageId)                        │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│              AbstractDescription (Base Class)                │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  + getDescription(languageId)                        │   │
│  │  + getDescriptionDTO(languageId)                     │   │
│  │  + setDescription(content, languageId)               │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    Database Layer                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  international_description table                     │   │
│  │  - table_id (item table reference)                   │   │
│  │  - foreign_id (product ID)                           │   │
│  │  - psudo_column (label = "description")              │   │
│  │  - language_id (1=English, 2=Spanish, etc.)          │   │
│  │  - content (actual product name)                     │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## How It Works

### 1. Product List Display (_products.gsp)

**Location**: `grails-app/views/product/_products.gsp`

```gsp
<g:each var="product" in="${products}">
    <tr id="product-${product.id}">
        <td>
            <g:remoteLink class="cell double" action="show" id="${product.id}">
                <strong>
                    ${StringUtils.abbreviate(
                        StringEscapeUtils.escapeHtml(
                            product?.getDescription(session['language_id'])
                        ), 45
                    )}
                </strong>
                <em><g:message code="table.id.format" args="[product.id as String]"/></em>
            </g:remoteLink>
        </td>
    </tr>
</g:each>
```

**Key Points**:
- Uses `product.getDescription(session['language_id'])` to fetch localized name
- Abbreviates to 45 characters for display
- Escapes HTML to prevent XSS attacks
- Shows product ID below the name

### 2. Product Detail Display (_show.gsp)

**Location**: `grails-app/views/product/_show.gsp`

```gsp
<div class="heading">
    <strong>
        ${selectedProduct?.internalNumber}
        <g:if test="${selectedProduct.deleted}">
            <span style="color: #ff0000;">
                (<g:message code="object.deleted.title"/>)
            </span>
        </g:if>
    </strong>
</div>

<p class="description">
    ${selectedProduct.description}
</p>
```

**Key Points**:
- **Heading**: Shows `internalNumber` (Product Code/SKU)
- **Description**: Shows full product name via `description` property
- Marks deleted products in red

---

## Data Model

### Database Schema

```
┌─────────────────────────────────────────────────────────┐
│              jbilling_table                              │
├─────────────────────────────────────────────────────────┤
│ id: 1                                                    │
│ name: "item"                                             │
└─────────────────────────────────────────────────────────┘
                            │
                            │ (table_id reference)
                            ▼
┌─────────────────────────────────────────────────────────┐
│         international_description                        │
├─────────────────────────────────────────────────────────┤
│ table_id: 1 (item table)                                │
│ foreign_id: 100 (product ID)                            │
│ psudo_column: "description"                             │
│ language_id: 1 (English)                                │
│ content: "Monthly Subscription"                         │
├─────────────────────────────────────────────────────────┤
│ table_id: 1                                             │
│ foreign_id: 100                                         │
│ psudo_column: "description"                             │
│ language_id: 2 (Spanish)                                │
│ content: "Suscripción Mensual"                          │
├─────────────────────────────────────────────────────────┤
│ table_id: 1                                             │
│ foreign_id: 100                                         │
│ psudo_column: "description"                             │
│ language_id: 3 (French)                                 │
│ content: "Abonnement Mensuel"                           │
└─────────────────────────────────────────────────────────┘
```

### Entity Relationship

```
ItemDTO (Product)
├─ id: 100
├─ internalNumber: "PROD-001" (Product Code)
├─ glCode: "4000"
└─ description: (transient, fetched from international_description)

AbstractDescription (Base Class)
├─ getDescription() → Fetches English by default
├─ getDescription(languageId) → Fetches specific language
└─ setDescription(content, languageId) → Saves translation
```

---

## Implementation Details

### AbstractDescription.java

**Key Methods**:

```java
// Get description for specific language
public String getDescription(Integer languageId) {
    InternationalDescriptionDTO description = getDescriptionDTO(languageId);
    return description != null 
        ? description.getContent() 
        : (!LANGUAGE_ENGLISH_ID.equals(languageId) 
            ? getDescription(LANGUAGE_ENGLISH_ID) 
            : null);
}

// Get description DTO from database
public InternationalDescriptionDTO getDescriptionDTO(Integer languageId) {
    JbillingTableDAS tableDas = Context.getBean(Context.Name.JBILLING_TABLE_DAS);
    JbillingTable table = tableDas.findByName(getTable());
    
    InternationalDescriptionId id = new InternationalDescriptionId(
        table.getId(), 
        getId(), 
        "description", 
        languageId
    );
    return new DescriptionDAS().findNow(id);
}

// Save description for specific language
public void setDescription(String content, Integer languageId) {
    JbillingTableDAS tableDas = Context.getBean(Context.Name.JBILLING_TABLE_DAS);
    JbillingTable table = tableDas.findByName(getTable());
    
    InternationalDescriptionId id = new InternationalDescriptionId(
        table.getId(), 
        getId(), 
        "description", 
        languageId
    );
    InternationalDescriptionDTO desc = new InternationalDescriptionDTO(id, content);
    new DescriptionDAS().save(desc);
}
```

**Fallback Logic**:
1. Try to fetch description in requested language
2. If not found, fallback to English (language_id = 1)
3. If English not found, return null

---

## Display Flow Diagram

```
User Opens Product List
         │
         ▼
┌─────────────────────────┐
│ ProductController.list()│
│ - Get session language  │
│ - Query products        │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Render _products.gsp    │
│ Loop through products   │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────────────────────────┐
│ For each product:                            │
│ product.getDescription(session['language_id'])│
└────────┬────────────────────────────────────┘
         │
         ▼
┌─────────────────────────┐
│ ItemDTO.getDescription()│
│ (inherited from         │
│  AbstractDescription)   │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────────────────────────┐
│ AbstractDescription.getDescription()         │
│ 1. Build composite key:                     │
│    - table_id (from jbilling_table)         │
│    - foreign_id (product.id)                │
│    - psudo_column ("description")           │
│    - language_id (from session)             │
│ 2. Query international_description table    │
│ 3. Return content or fallback to English    │
└────────┬────────────────────────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Display on UI:          │
│ "Monthly Subscription"  │
│ (or localized version)  │
└─────────────────────────┘
```

---

## Multi-Language Example

### Scenario: User with Spanish Language Preference

**Session**: `language_id = 2` (Spanish)

**Product**: ID = 100

**Database**:
```sql
SELECT * FROM international_description 
WHERE table_id = 1 
  AND foreign_id = 100 
  AND psudo_column = 'description';
```

**Result**:
| language_id | content                |
|-------------|------------------------|
| 1 (English) | Monthly Subscription   |
| 2 (Spanish) | Suscripción Mensual    |
| 3 (French)  | Abonnement Mensuel     |

**UI Display**: "Suscripción Mensual"

### Scenario: User with German Language (Not Configured)

**Session**: `language_id = 4` (German)

**Fallback Logic**:
1. Try German (language_id = 4) → Not found
2. Fallback to English (language_id = 1) → Found
3. Display: "Monthly Subscription"

---

## Key Components

### 1. Session Language

Stored in HTTP session:
```groovy
session['language_id'] // e.g., 1 for English, 2 for Spanish
```

### 2. Product Code vs Product Name

- **Product Code** (`internalNumber`): Stored directly in `item` table
  - Example: "PROD-001", "SKU-12345"
  - Used as heading in detail view
  - Language-independent

- **Product Name** (`description`): Stored in `international_description` table
  - Example: "Monthly Subscription"
  - Multi-language support
  - Used in lists and descriptions

### 3. Display Locations

**Product List**:
- Shows: Localized description (abbreviated to 45 chars)
- Format: Bold text with product ID below

**Product Detail**:
- Heading: Product code (`internalNumber`)
- Description: Full localized name
- Additional: Meta fields, prices, categories

**Invoices/Orders**:
- Uses localized description based on customer's language preference

---

## Summary

Product names in jBilling are displayed through:

1. **Multi-language Storage**: `international_description` table
2. **Session-based Retrieval**: Uses user's language preference
3. **Fallback Mechanism**: Defaults to English if translation missing
4. **Inheritance Pattern**: `ItemDTO` → `AbstractDescription` → Database
5. **UI Rendering**: GSP views call `getDescription(languageId)`

This architecture enables:
- ✅ Multi-language support
- ✅ Centralized translation management
- ✅ Automatic fallback to default language
- ✅ Consistent display across all views
- ✅ Easy addition of new languages
