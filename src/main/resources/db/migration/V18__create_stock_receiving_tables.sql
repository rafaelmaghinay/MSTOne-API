-- ============================================================
-- V18: INVENTORY STOCK RECEIVING MODULE (PHASE 2)
-- ============================================================

-- 1. Seed any additional Phase 1 recommended categories
INSERT INTO item_categories (category_code, category_name, description)
VALUES
    ('CLEANING_SANITATION', 'Cleaning & Sanitation', 'Detergents, chlorine, sanitizing chemicals'),
    ('IT_EQUIPMENT', 'IT Equipment', 'Computers, printers, monitors, networking devices'),
    ('FURNITURE_FIXTURES', 'Furniture & Fixtures', 'Tables, chairs, desks, storage cabinets'),
    ('MAINTENANCE_SUPPLIES', 'Maintenance Supplies', 'Paint, electrical supplies, plumbing materials')
ON CONFLICT (category_code) DO NOTHING;

-- 2. Create stock_receipts table
CREATE TABLE IF NOT EXISTS stock_receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_number VARCHAR(50) NOT NULL UNIQUE,
    supplier_name VARCHAR(150) NOT NULL,
    supplier_id UUID,
    purchase_order_id UUID,
    purchase_order_number VARCHAR(100),
    delivery_date DATE NOT NULL,
    delivery_receipt_number VARCHAR(100),
    invoice_number VARCHAR(100),
    received_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    purchased_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'RECEIVED', 'CANCELLED')),
    total_amount NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    remarks TEXT,
    confirmed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_stock_receipts_number ON stock_receipts (receipt_number);
CREATE INDEX IF NOT EXISTS idx_stock_receipts_status ON stock_receipts (status);
CREATE INDEX IF NOT EXISTS idx_stock_receipts_date ON stock_receipts (delivery_date);
CREATE INDEX IF NOT EXISTS idx_stock_receipts_warehouse ON stock_receipts (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_stock_receipts_receiver ON stock_receipts (received_by);
CREATE INDEX IF NOT EXISTS idx_stock_receipts_purchaser ON stock_receipts (purchased_by);

-- 3. Create stock_receipt_items table
CREATE TABLE IF NOT EXISTS stock_receipt_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    stock_receipt_id UUID NOT NULL REFERENCES stock_receipts(id) ON DELETE CASCADE,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    ordered_quantity NUMERIC(12, 2),
    delivered_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (delivered_quantity >= 0),
    accepted_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (accepted_quantity >= 0),
    rejected_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (rejected_quantity >= 0),
    unit_cost NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (unit_cost >= 0),
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT stock_receipt_items_qty_check CHECK (accepted_quantity + rejected_quantity <= delivered_quantity)
);

CREATE INDEX IF NOT EXISTS idx_receipt_items_receipt ON stock_receipt_items (stock_receipt_id);
CREATE INDEX IF NOT EXISTS idx_receipt_items_item ON stock_receipt_items (item_id);
CREATE INDEX IF NOT EXISTS idx_receipt_items_location ON stock_receipt_items (location_id);

-- 4. Create stock_receipt_assets table (For receiving individual assets/equipment)
CREATE TABLE IF NOT EXISTS stock_receipt_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_item_id UUID NOT NULL REFERENCES stock_receipt_items(id) ON DELETE CASCADE,
    asset_tag VARCHAR(50) NOT NULL UNIQUE,
    serial_number VARCHAR(100),
    brand VARCHAR(100),
    model VARCHAR(100),
    condition VARCHAR(50) NOT NULL DEFAULT 'GOOD',
    created_asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_receipt_assets_item ON stock_receipt_assets (receipt_item_id);
