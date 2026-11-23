-- ============================================================
-- V19: INVENTORY ISSUANCE & RETURNS MODULE (PHASE 3)
-- ============================================================

-- 1. Create stock_issuances table
CREATE TABLE IF NOT EXISTS stock_issuances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issuance_number VARCHAR(50) NOT NULL UNIQUE,
    issued_to_employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    issued_by_employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    department_id UUID REFERENCES departments(id) ON DELETE SET NULL,
    issuance_date DATE NOT NULL DEFAULT CURRENT_DATE,
    purpose TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ISSUED', 'PARTIALLY_RETURNED', 'RETURNED', 'CANCELLED')),
    remarks TEXT,
    confirmed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_stock_issuances_number ON stock_issuances (issuance_number);
CREATE INDEX IF NOT EXISTS idx_stock_issuances_status ON stock_issuances (status);
CREATE INDEX IF NOT EXISTS idx_stock_issuances_date ON stock_issuances (issuance_date);
CREATE INDEX IF NOT EXISTS idx_stock_issuances_recipient ON stock_issuances (issued_to_employee_id);
CREATE INDEX IF NOT EXISTS idx_stock_issuances_issuer ON stock_issuances (issued_by_employee_id);
CREATE INDEX IF NOT EXISTS idx_stock_issuances_department ON stock_issuances (department_id);

-- 2. Create stock_issuance_items table
CREATE TABLE IF NOT EXISTS stock_issuance_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issuance_id UUID NOT NULL REFERENCES stock_issuances(id) ON DELETE CASCADE,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    quantity_issued NUMERIC(12, 2) NOT NULL CHECK (quantity_issued > 0),
    quantity_returned NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (quantity_returned >= 0),
    condition_on_release VARCHAR(20) NOT NULL DEFAULT 'GOOD',
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT stock_issuance_items_returned_check CHECK (quantity_returned <= quantity_issued)
);

CREATE INDEX IF NOT EXISTS idx_issuance_items_issuance ON stock_issuance_items (issuance_id);
CREATE INDEX IF NOT EXISTS idx_issuance_items_item ON stock_issuance_items (item_id);
CREATE INDEX IF NOT EXISTS idx_issuance_items_asset ON stock_issuance_items (asset_id);
CREATE INDEX IF NOT EXISTS idx_issuance_items_location ON stock_issuance_items (location_id);

-- 3. Create stock_returns table
CREATE TABLE IF NOT EXISTS stock_returns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    return_number VARCHAR(50) NOT NULL UNIQUE,
    issuance_id UUID REFERENCES stock_issuances(id) ON DELETE SET NULL,
    returned_by_employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    received_by_employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    return_date DATE NOT NULL DEFAULT CURRENT_DATE,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_stock_returns_number ON stock_returns (return_number);
CREATE INDEX IF NOT EXISTS idx_stock_returns_issuance ON stock_returns (issuance_id);
CREATE INDEX IF NOT EXISTS idx_stock_returns_date ON stock_returns (return_date);
CREATE INDEX IF NOT EXISTS idx_stock_returns_returned_by ON stock_returns (returned_by_employee_id);
CREATE INDEX IF NOT EXISTS idx_stock_returns_received_by ON stock_returns (received_by_employee_id);

-- 4. Create stock_return_items table
CREATE TABLE IF NOT EXISTS stock_return_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    stock_return_id UUID NOT NULL REFERENCES stock_returns(id) ON DELETE CASCADE,
    issuance_item_id UUID REFERENCES stock_issuance_items(id) ON DELETE SET NULL,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    quantity_returned NUMERIC(12, 2) NOT NULL CHECK (quantity_returned > 0),
    condition_on_return VARCHAR(20) NOT NULL DEFAULT 'GOOD',
    accepted_back_to_inventory BOOLEAN NOT NULL DEFAULT true,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_return_items_return ON stock_return_items (stock_return_id);
CREATE INDEX IF NOT EXISTS idx_return_items_issuance_item ON stock_return_items (issuance_item_id);
CREATE INDEX IF NOT EXISTS idx_return_items_item ON stock_return_items (item_id);
CREATE INDEX IF NOT EXISTS idx_return_items_asset ON stock_return_items (asset_id);
CREATE INDEX IF NOT EXISTS idx_return_items_location ON stock_return_items (location_id);
