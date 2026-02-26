-- Product Catalog Service - Database Migration Script
-- Version: 2.0.0
-- Description: Use existing legacy tables - NO NEW TABLES NEEDED
-- The legacy jBilling database already has all required tables

-- ============================================
-- IMPORTANT: This microservice uses EXISTING tables
-- ============================================
-- All tables below already exist in the legacy database:
-- - item (products)
-- - item_type (categories)
-- - item_price (prices)
-- - item_type_map (product-category mapping)
-- - item_type_exclude_map (excluded categories)
-- - item_dependency (product dependencies)
-- - meta_field_value (custom fields)
-- - item_meta_field_map (product meta fields)
-- - item_type_meta_field_map (category meta fields)
-- - asset_status (asset statuses)

-- ============================================
-- 1. Verify Required Tables Exist
-- ============================================

DO $$
BEGIN
    -- Check if all required tables exist
    IF NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item') THEN
        RAISE EXCEPTION 'Table item does not exist. Please use the legacy database.';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_type') THEN
        RAISE EXCEPTION 'Table item_type does not exist. Please use the legacy database.';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_price') THEN
        RAISE EXCEPTION 'Table item_price does not exist. Please use the legacy database.';
    END IF;
    
    RAISE NOTICE 'All required tables exist. Using legacy database schema.';
END $$;

-- ============================================
-- 2. Add Missing Indexes (if not exist)
-- ============================================

-- Product indexes
CREATE INDEX IF NOT EXISTS idx_item_entity_id ON item(entity_id);
CREATE INDEX IF NOT EXISTS idx_item_deleted ON item(deleted);
CREATE INDEX IF NOT EXISTS idx_item_global ON item(global);
CREATE INDEX IF NOT EXISTS idx_item_internal_number ON item(internal_number);
CREATE INDEX IF NOT EXISTS idx_item_asset_mgmt ON item(asset_management_enabled);

-- Category indexes
CREATE INDEX IF NOT EXISTS idx_item_type_entity_id ON item_type(entity_id);
CREATE INDEX IF NOT EXISTS idx_item_type_parent_id ON item_type(parent_id);
CREATE INDEX IF NOT EXISTS idx_item_type_global ON item_type(global);

-- Mapping table indexes (if tables exist)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_type_map') THEN
        CREATE INDEX IF NOT EXISTS idx_item_type_map_item ON item_type_map(item_id);
        CREATE INDEX IF NOT EXISTS idx_item_type_map_type ON item_type_map(type_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_type_exclude_map') THEN
        CREATE INDEX IF NOT EXISTS idx_item_type_exclude_item ON item_type_exclude_map(item_id);
        CREATE INDEX IF NOT EXISTS idx_item_type_exclude_type ON item_type_exclude_map(type_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_dependency') THEN
        CREATE INDEX IF NOT EXISTS idx_item_dependency_item ON item_dependency(item_id);
        CREATE INDEX IF NOT EXISTS idx_item_dependency_dep_item ON item_dependency(dependent_object_id);
        CREATE INDEX IF NOT EXISTS idx_item_dependency_dep_type ON item_dependency(dependent_object_type_id);
        CREATE INDEX IF NOT EXISTS idx_item_dependency_type ON item_dependency(type_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'meta_field_value') THEN
        CREATE INDEX IF NOT EXISTS idx_meta_field_value_name ON meta_field_value(meta_field_name_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_meta_field_map') THEN
        CREATE INDEX IF NOT EXISTS idx_item_meta_map_item ON item_meta_field_map(item_id);
        CREATE INDEX IF NOT EXISTS idx_item_meta_map_value ON item_meta_field_map(meta_field_value_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'item_type_meta_field_map') THEN
        CREATE INDEX IF NOT EXISTS idx_type_meta_map_type ON item_type_meta_field_map(item_type_id);
        CREATE INDEX IF NOT EXISTS idx_type_meta_map_value ON item_type_meta_field_map(meta_field_value_id);
    END IF;
    
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'asset_status') THEN
        CREATE INDEX IF NOT EXISTS idx_asset_status_type ON asset_status(item_type_id);
        CREATE INDEX IF NOT EXISTS idx_asset_status_deleted ON asset_status(deleted);
        CREATE INDEX IF NOT EXISTS idx_asset_status_default ON asset_status(is_default);
    END IF;
END $$;

-- Price indexes
CREATE INDEX IF NOT EXISTS idx_item_price_item ON item_price(item_id);
CREATE INDEX IF NOT EXISTS idx_item_price_currency ON item_price(currency_id);

-- ============================================
-- 3. Verification Report
-- ============================================

DO $$
DECLARE
    table_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO table_count
    FROM information_schema.tables 
    WHERE table_schema = 'public' 
    AND table_name IN (
        'item', 'item_type', 'item_price',
        'item_type_map', 'item_type_exclude_map', 
        'item_dependency', 'meta_field_value',
        'item_meta_field_map', 'item_type_meta_field_map',
        'asset_status'
    );
    
    RAISE NOTICE 'Found % out of 10 required tables', table_count;
    
    IF table_count >= 3 THEN
        RAISE NOTICE 'Core tables exist. Product Catalog Service ready.';
    ELSE
        RAISE WARNING 'Some tables missing. Check database configuration.';
    END IF;
END $$;

-- ============================================
-- Migration Complete - Using Legacy Database
-- ============================================
