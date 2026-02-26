# Product Catalog Service - Legacy Database Configuration

## Overview

The Product Catalog microservice **uses the existing legacy jBilling database**. No new tables are created. All entities map directly to existing legacy tables.

---

## Database Configuration

### application.yml

```yaml
spring:
  datasource:
    # Point to the SAME database as legacy jBilling
    url: jdbc:postgresql://localhost:5432/jbilling
    username: jbilling_user
    password: your_password
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      # IMPORTANT: Use 'validate' or 'none' - DO NOT use 'create' or 'update'
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    show-sql: false
```

### Key Points

1. **Same Database**: Use the exact same database as legacy jBilling
2. **DDL Auto**: Set to `validate` to ensure schema matches without modifications
3. **No Schema Changes**: The microservice reads/writes to existing tables

---

## Table Mapping

### Core Tables (Already Exist)

| Entity Class | Legacy Table | Purpose |
|--------------|--------------|---------|
| Product | `item` | Products/items |
| ItemType | `item_type` | Categories |
| ItemPrice | `item_price` | Product prices |
| ItemDependency | `item_dependency` | Product dependencies |
| MetaFieldValue | `meta_field_value` | Custom fields |
| AssetStatus | `asset_status` | Asset statuses |

### Relationship Tables (Already Exist)

| Purpose | Legacy Table |
|---------|--------------|
| Product-Category mapping | `item_type_map` |
| Excluded categories | `item_type_exclude_map` |
| Product meta fields | `item_meta_field_map` |
| Category meta fields | `item_type_meta_field_map` |

---

## Migration Strategy

### Phase 1: Shared Database (Current)
```
┌─────────────────┐
│  Legacy jBilling│
│   (Monolith)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   PostgreSQL    │
│   (jbilling)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Product Catalog │
│  Microservice   │
└─────────────────┘
```

**Benefits:**
- ✅ No data migration needed
- ✅ Zero downtime
- ✅ Gradual transition
- ✅ Easy rollback

**Considerations:**
- Both systems access same tables
- Coordinate schema changes
- Monitor database locks

### Phase 2: Database Per Service (Future)
```
┌─────────────────┐     ┌─────────────────┐
│  Legacy jBilling│     │ Product Catalog │
│   (Monolith)    │     │  Microservice   │
└────────┬────────┘     └────────┬────────┘
         │                       │
         ▼                       ▼
┌─────────────────┐     ┌─────────────────┐
│   PostgreSQL    │     │   PostgreSQL    │
│  (legacy_db)    │     │  (catalog_db)   │
└─────────────────┘     └─────────────────┘
```

**When to migrate:**
- After all services are microservices
- When legacy system is decommissioned
- When database becomes bottleneck

---

## Data Consistency

### Strangler Fig Pattern

1. **Read from Legacy DB**: Microservice reads existing data
2. **Write to Legacy DB**: Microservice writes to same tables
3. **Shared Schema**: Both systems use same schema
4. **Gradual Migration**: Route traffic gradually to microservice

### Transaction Management

```java
@Transactional
public Product createProduct(ProductDTO dto) {
    // All operations in single transaction
    // Ensures data consistency
    Product product = productRepository.save(product);
    updateProductCategories(product, dto.getCategoryIds());
    return product;
}
```

---

## Connection Configuration

### Recommended Settings

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### Connection Pool Sizing

**Formula**: `connections = ((core_count * 2) + effective_spindle_count)`

Example for 4 cores, 1 disk:
- Legacy: 6 connections
- Microservice: 4 connections
- Total: 10 connections

---

## Schema Validation

### On Startup

The microservice validates:
1. All required tables exist
2. Column types match entities
3. Foreign keys are valid
4. Indexes exist

### Validation Query

```sql
-- Check required tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name IN (
    'item', 'item_type', 'item_price',
    'item_type_map', 'item_dependency',
    'meta_field_value', 'asset_status'
);
```

---

## Performance Optimization

### Indexes (Already Exist in Legacy)

The migration script adds missing indexes:
- `idx_item_entity_id` - Filter by entity
- `idx_item_deleted` - Filter active items
- `idx_item_global` - Filter global items
- `idx_item_type_map_item` - Product-category joins
- `idx_item_dependency_item` - Dependency lookups

### Query Optimization

```java
// Use LAZY loading for relationships
@ManyToMany(fetch = FetchType.LAZY)
private Set<ItemType> itemTypes;

// Use indexed columns in WHERE clauses
@Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.entityId = ?1")
List<Product> findByEntityId(Integer entityId);

// For BOOLEAN columns, use true/false (not 1/0)
@Query("SELECT it FROM ItemType it WHERE it.entityId = ?1 OR it.global = true")
List<ItemType> findByEntityIdOrGlobal(Integer entityId);
```

---

## Monitoring

### Key Metrics

1. **Database Connections**
   - Monitor active connections
   - Watch for connection leaks
   - Alert on pool exhaustion

2. **Query Performance**
   - Slow query log
   - Query execution time
   - N+1 query detection

3. **Lock Contention**
   - Table locks
   - Row locks
   - Deadlocks

### Logging

```yaml
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
    com.jbilling.catalog: DEBUG
```

---

## Troubleshooting

### Issue: "Table does not exist"

**Solution**: Verify database connection points to legacy database

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling  # Correct database name
```

### Issue: "Column type mismatch" or "operator does not exist: boolean = integer"

**Solution**: Check entity field types match database columns

```java
// ❌ WRONG - Database column is BOOLEAN but entity uses Integer
@Column(name = "global")
private Integer global;

// ✅ CORRECT - Match database BOOLEAN type
@Column(name = "global")
private Boolean global;

// Common BOOLEAN columns in jBilling:
// - item_type: global, allow_asset_management, internal, one_per_customer, one_per_order
// - item: has_decimals, standardized, percentage
```

### Issue: "Foreign key constraint violation"

**Solution**: Ensure referenced records exist before creating relationships

```java
// Check category exists before assigning
ItemType category = itemTypeRepository.findById(categoryId)
    .orElseThrow(() -> new RuntimeException("Category not found"));
```

---

## Testing with Legacy Database

### Integration Tests

```java
@SpringBootTest
@Transactional
class ProductServiceIntegrationTest {
    
    @Test
    void shouldReadExistingProducts() {
        // Test reads existing legacy data
        List<Product> products = productService.getAllProducts();
        assertThat(products).isNotEmpty();
    }
    
    @Test
    @Rollback  // Don't commit test data
    void shouldCreateProduct() {
        ProductDTO dto = new ProductDTO();
        dto.setInternalNumber("TEST-001");
        
        Product product = productService.createProduct(dto);
        assertThat(product.getId()).isNotNull();
    }
}
```

### Test Database

For isolated testing, use a copy of legacy database:

```yaml
# application-test.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling_test
```

---

## Deployment Checklist

- [ ] Verify database connection to legacy DB
- [ ] Set `ddl-auto: validate`
- [ ] Run schema validation
- [ ] Test read operations with existing data
- [ ] Test write operations (in transaction)
- [ ] Monitor database connections
- [ ] Check query performance
- [ ] Verify no schema changes made

---

## Summary

✅ **No New Tables**: Uses existing legacy database
✅ **Zero Migration**: No data migration needed
✅ **Shared Access**: Both systems access same tables
✅ **Gradual Transition**: Strangler fig pattern
✅ **Easy Rollback**: Can revert to legacy anytime

**Configuration**: Point to legacy database, set `ddl-auto: validate`, deploy!
