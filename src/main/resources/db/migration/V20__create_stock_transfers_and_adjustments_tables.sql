-- ============================================================
-- V20: INVENTORY TRANSFERS & PHYSICAL ADJUSTMENTS MODULE (PHASE 4)
-- ============================================================

-- 1. Create stock_transfers table
CREATE TABLE IF NOT EXISTS stock_transfers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transfer_number VARCHAR(50) NOT NULL UNIQUE,
    source_warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    destination_warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    transfer_date DATE NOT NULL DEFAULT CURRENT_DATE,
    requested_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    approved_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    transferred_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    received_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'IN_TRANSIT', 'COMPLETED', 'CANCELLED')),
    purpose TEXT,
    remarks TEXT,
    confirmed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_stock_transfers_number ON stock_transfers (transfer_number);
CREATE INDEX IF NOT EXISTS idx_stock_transfers_status ON stock_transfers (status);
CREATE INDEX IF NOT EXISTS idx_stock_transfers_date ON stock_transfers (transfer_date);
CREATE INDEX IF NOT EXISTS idx_stock_transfers_src_wh ON stock_transfers (source_warehouse_id);
CREATE INDEX IF NOT EXISTS idx_stock_transfers_dest_wh ON stock_transfers (destination_warehouse_id);

-- 2. Create stock_transfer_items table
CREATE TABLE IF NOT EXISTS stock_transfer_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transfer_id UUID NOT NULL REFERENCES stock_transfers(id) ON DELETE CASCADE,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    from_location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    to_location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    quantity NUMERIC(12, 2) NOT NULL CHECK (quantity > 0),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_transfer_items_transfer ON stock_transfer_items (transfer_id);
CREATE INDEX IF NOT EXISTS idx_transfer_items_item ON stock_transfer_items (item_id);
CREATE INDEX IF NOT EXISTS idx_transfer_items_asset ON stock_transfer_items (asset_id);
CREATE INDEX IF NOT EXISTS idx_transfer_items_from_loc ON stock_transfer_items (from_location_id);
CREATE INDEX IF NOT EXISTS idx_transfer_items_to_loc ON stock_transfer_items (to_location_id);

-- 3. Create inventory_adjustments table
CREATE TABLE IF NOT EXISTS inventory_adjustments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    adjustment_number VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    adjustment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    adjusted_by UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    approved_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    reason VARCHAR(50) NOT NULL CHECK (reason IN ('PHYSICAL_COUNT', 'DAMAGED', 'EXPIRED', 'SHRINKAGE', 'FOUND', 'SYSTEM_CORRECTION')),
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'APPROVED', 'CANCELLED')),
    remarks TEXT,
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_inv_adjustments_number ON inventory_adjustments (adjustment_number);
CREATE INDEX IF NOT EXISTS idx_inv_adjustments_status ON inventory_adjustments (status);
CREATE INDEX IF NOT EXISTS idx_inv_adjustments_date ON inventory_adjustments (adjustment_date);
CREATE INDEX IF NOT EXISTS idx_inv_adjustments_wh ON inventory_adjustments (warehouse_id);

-- 4. Create inventory_adjustment_items table
CREATE TABLE IF NOT EXISTS inventory_adjustment_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    adjustment_id UUID NOT NULL REFERENCES inventory_adjustments(id) ON DELETE CASCADE,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    book_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (book_quantity >= 0),
    physical_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (physical_quantity >= 0),
    discrepancy_quantity NUMERIC(12, 2) NOT NULL,
    unit_cost NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (unit_cost >= 0),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_adjustment_items_adj ON inventory_adjustment_items (adjustment_id);
CREATE INDEX IF NOT EXISTS idx_adjustment_items_item ON inventory_adjustment_items (item_id);
CREATE INDEX IF NOT EXISTS idx_adjustment_items_location ON inventory_adjustment_items (location_id);
CREATE INDEX IF NOT EXISTS idx_adjustment_items_asset ON inventory_adjustment_items (asset_id);
