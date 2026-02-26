# Boolean Type Fixes - REVERTED

## Status: REVERTED ❌

The boolean type fixes have been reverted back to Integer types due to code compatibility issues.

## Issue
PostgreSQL BOOLEAN columns (storing `t`/`f`) were mapped to Java `Boolean` types, but this caused compatibility issues with the existing codebase.

## Reverted Changes

All entities and DTOs have been reverted back to using `Integer` types for boolean fields:

### Product.java (item table)
Reverted back to `Integer`:
- `hasDecimals`
- `percentage`
- `priceManual`
- `standardAvailability`
- `assetManagementEnabled`
- `global`

### ItemType.java (item_type table)
Reverted back to `Integer`:
- `internal`
- `global`
- `allowAssetManagement`
- `onePerOrder`
- `onePerCustomer`

### AssetStatus.java (asset_status table)
Reverted back to `Integer`:
- `isDefault`
- `isAvailable`
- `isOrderSaved`

### MetaFieldValue.java (meta_field_value table)
Reverted back to `Integer`:
- `booleanValue`

## Reverted DTOs

### ProductDTO.java
Reverted to `Integer`:
- `hasDecimals`
- `percentage`
- `priceManual`
- `standardAvailability`
- `assetManagementEnabled`
- `global`

### CategoryDTO.java
Reverted to `Integer`:
- `internal`
- `global`
- `allowAssetManagement`
- `onePerOrder`
- `onePerCustomer`

### AssetStatusDTO.java
Reverted to `Integer`:
- `isDefault`
- `isAvailable`
- `isOrderSaved`

## Reverted Repository Queries

### ItemTypeRepository.java
- `it.global = true` → `it.global = 1`

### AssetStatusRepository.java
- `a.isDefault = true` → `a.isDefault = 1`

## Current State

- [x] All boolean fields reverted to Integer type
- [x] All queries use `1`/`0` instead of `true`/`false`
- [x] DTOs match entity types
- [x] Repository queries use integer comparisons

## Notes

- Using Integer type for boolean fields maintains compatibility with existing code
- Database still stores `t`/`f` but Hibernate handles the conversion
- Queries use integer comparisons (`= 1`, `= 0`) for boolean logic
- This approach maintains legacy jBilling compatibility
