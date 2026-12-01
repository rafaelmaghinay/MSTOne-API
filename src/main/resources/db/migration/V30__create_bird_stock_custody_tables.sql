-- ============================================================
-- V30: BIRD STOCK CUSTODY MODULE & PHASE 10 ERP INTEGRATION
-- ============================================================

-- 1. Seed Stock Custodian role and additional plant inventory categories
INSERT INTO roles (role_name, description)
VALUES
    ('Stock Custodian', 'Bird Stock Custodian responsible for live and dressed chicken custody, handover confirmation, releases, transfers, and physical counts')
ON CONFLICT (role_name) DO NOTHING;

INSERT INTO item_categories (category_code, category_name, description)
VALUES
    ('CLEANING_SANITATION', 'Cleaning & Sanitation Chemicals', 'Food-grade sanitizers, chlorine, alkaline/acid detergents, disinfectants'),
    ('PPE_UNIFORMS', 'PPE & Uniforms', 'Hairnets, aprons, rubber boots, food-grade gloves, lab coats, face masks')
ON CONFLICT (category_code) DO NOTHING;

-- 2. Bird Stock Products (Classifications of Live & Dressed Chicken Stocks)
CREATE TABLE IF NOT EXISTS bird_stock_products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_code VARCHAR(50) NOT NULL UNIQUE,
    product_name VARCHAR(150) NOT NULL,
    stock_category VARCHAR(30) NOT NULL CHECK (stock_category IN ('LIVE_CHICKEN', 'DRESSED_CHICKEN')),
    classification VARCHAR(50), -- e.g. LIVE_BROILER, REGULAR_WHOLE, FCB, FCC_RECOVERED, BY_PRODUCT
    unit_of_measure VARCHAR(30) NOT NULL DEFAULT 'HEADS_AND_KG',
    track_heads BOOLEAN NOT NULL DEFAULT TRUE,
    track_weight BOOLEAN NOT NULL DEFAULT TRUE,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_products_category ON bird_stock_products(stock_category);
CREATE INDEX IF NOT EXISTS idx_bird_stock_products_active ON bird_stock_products(is_active);

-- 3. Bird Stock Locations (Physical Storage Locations for Live & Dressed Stocks)
CREATE TABLE IF NOT EXISTS bird_stock_locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    location_code VARCHAR(50) NOT NULL UNIQUE,
    location_name VARCHAR(150) NOT NULL,
    location_type VARCHAR(30) NOT NULL CHECK (location_type IN ('LIVE_HOLDING', 'COLD_STORAGE', 'DISPATCH')),
    temperature_zone VARCHAR(50),
    capacity_heads INTEGER,
    capacity_weight_kg NUMERIC(12, 3),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_locations_type ON bird_stock_locations(location_type);
CREATE INDEX IF NOT EXISTS idx_bird_stock_locations_active ON bird_stock_locations(is_active);

-- 4. Bird Stock Balances (Transactional current balance strictly updated alongside ledger movements)
CREATE TABLE IF NOT EXISTS bird_stock_balances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    heads_on_hand INTEGER NOT NULL DEFAULT 0 CHECK (heads_on_hand >= 0),
    weight_kg_on_hand NUMERIC(12, 3) NOT NULL DEFAULT 0.000 CHECK (weight_kg_on_hand >= 0),
    last_movement_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_bird_stock_balance_product_location UNIQUE (product_id, location_id)
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_balances_product ON bird_stock_balances(product_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_balances_location ON bird_stock_balances(location_id);

-- 5. Bird Stock Movements (Central immutable ledger of all stock increases, decreases, and transfers)
CREATE TABLE IF NOT EXISTS bird_stock_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    movement_number VARCHAR(50) NOT NULL UNIQUE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    movement_type VARCHAR(40) NOT NULL,
    direction VARCHAR(10) NOT NULL CHECK (direction IN ('IN', 'OUT')),
    heads_delta INTEGER NOT NULL DEFAULT 0,
    weight_kg_delta NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    balance_heads_after INTEGER NOT NULL DEFAULT 0,
    balance_weight_kg_after NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    reference_type VARCHAR(50),
    reference_id UUID,
    reference_number VARCHAR(100),
    production_order_id UUID REFERENCES production_orders(id) ON DELETE SET NULL,
    performed_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    movement_date TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_movements_product ON bird_stock_movements(product_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_movements_location ON bird_stock_movements(location_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_movements_date ON bird_stock_movements(movement_date DESC);
CREATE INDEX IF NOT EXISTS idx_bird_stock_movements_type ON bird_stock_movements(movement_type);
CREATE INDEX IF NOT EXISTS idx_bird_stock_movements_prod_order ON bird_stock_movements(production_order_id);

-- 6. Bird Stock Receipts (Receipts from Production Handover, Live Deliveries, or Authorized Sources)
CREATE TABLE IF NOT EXISTS bird_stock_receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_number VARCHAR(50) NOT NULL UNIQUE,
    receipt_type VARCHAR(40) NOT NULL CHECK (receipt_type IN ('PRODUCTION_HANDOVER', 'LIVE_DELIVERY', 'OPENING_BALANCE', 'EXTERNAL_SOURCE')),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_CONFIRMATION' CHECK (status IN ('PENDING_CONFIRMATION', 'CONFIRMED', 'CANCELLED')),
    receipt_date DATE NOT NULL DEFAULT CURRENT_DATE,
    production_order_id UUID REFERENCES production_orders(id) ON DELETE SET NULL,
    destination_location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    supplier_name VARCHAR(150),
    truck_plate_number VARCHAR(50),
    delivery_reference VARCHAR(100),
    initiated_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    initiated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirmed_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    confirmed_at TIMESTAMPTZ,
    has_discrepancy BOOLEAN NOT NULL DEFAULT FALSE,
    discrepancy_summary TEXT,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_receipts_status ON bird_stock_receipts(status);
CREATE INDEX IF NOT EXISTS idx_bird_stock_receipts_type ON bird_stock_receipts(receipt_type);
CREATE INDEX IF NOT EXISTS idx_bird_stock_receipts_date ON bird_stock_receipts(receipt_date DESC);
CREATE INDEX IF NOT EXISTS idx_bird_stock_receipts_prod_order ON bird_stock_receipts(production_order_id);

-- 7. Bird Stock Receipt Details (Expected vs Physically Received Quantities and Weights per Product)
CREATE TABLE IF NOT EXISTS bird_stock_receipt_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_id UUID NOT NULL REFERENCES bird_stock_receipts(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    expected_heads INTEGER NOT NULL DEFAULT 0,
    expected_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    received_heads INTEGER NOT NULL DEFAULT 0,
    received_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    variance_heads INTEGER NOT NULL DEFAULT 0,
    variance_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_receipt_details_receipt ON bird_stock_receipt_details(receipt_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_receipt_details_product ON bird_stock_receipt_details(product_id);

-- 8. Bird Stock Releases (Authorized Releases, Dispatches, and Live Issues to Production)
CREATE TABLE IF NOT EXISTS bird_stock_releases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    release_number VARCHAR(50) NOT NULL UNIQUE,
    release_type VARCHAR(40) NOT NULL CHECK (release_type IN ('ISSUE_TO_PRODUCTION', 'CUSTOMER_DISPATCH', 'QA_SAMPLE', 'OTHER_RELEASE')),
    status VARCHAR(30) NOT NULL DEFAULT 'POSTED' CHECK (status IN ('POSTED', 'CANCELLED')),
    release_date DATE NOT NULL DEFAULT CURRENT_DATE,
    source_location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    production_order_id UUID REFERENCES production_orders(id) ON DELETE SET NULL,
    recipient_name VARCHAR(150),
    destination VARCHAR(200),
    truck_plate_number VARCHAR(50),
    dispatch_reference VARCHAR(100),
    authorized_by VARCHAR(150),
    released_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    released_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_releases_type ON bird_stock_releases(release_type);
CREATE INDEX IF NOT EXISTS idx_bird_stock_releases_date ON bird_stock_releases(release_date DESC);
CREATE INDEX IF NOT EXISTS idx_bird_stock_releases_prod_order ON bird_stock_releases(production_order_id);

-- 9. Bird Stock Release Details (Quantities and Weights Released per Product)
CREATE TABLE IF NOT EXISTS bird_stock_release_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    release_id UUID NOT NULL REFERENCES bird_stock_releases(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    heads_released INTEGER NOT NULL DEFAULT 0 CHECK (heads_released >= 0),
    weight_kg_released NUMERIC(12, 3) NOT NULL DEFAULT 0.000 CHECK (weight_kg_released >= 0),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_release_details_release ON bird_stock_release_details(release_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_release_details_product ON bird_stock_release_details(product_id);

-- 10. Bird Stock Transfers (Transfers Between Custody Storage Locations)
CREATE TABLE IF NOT EXISTS bird_stock_transfers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transfer_number VARCHAR(50) NOT NULL UNIQUE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    from_location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    to_location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    heads_transferred INTEGER NOT NULL DEFAULT 0 CHECK (heads_transferred >= 0),
    weight_kg_transferred NUMERIC(12, 3) NOT NULL DEFAULT 0.000 CHECK (weight_kg_transferred >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    transferred_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    transferred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_bird_transfer_diff_locations CHECK (from_location_id <> to_location_id)
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_transfers_product ON bird_stock_transfers(product_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_transfers_date ON bird_stock_transfers(transferred_at DESC);

-- 11. Bird Stock Physical Counts (Physical Inventory Count Sessions)
CREATE TABLE IF NOT EXISTS bird_stock_counts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    count_number VARCHAR(50) NOT NULL UNIQUE,
    count_date DATE NOT NULL DEFAULT CURRENT_DATE,
    stock_category VARCHAR(30) NOT NULL DEFAULT 'ALL' CHECK (stock_category IN ('ALL', 'LIVE_CHICKEN', 'DRESSED_CHICKEN')),
    location_id UUID REFERENCES bird_stock_locations(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'FINALIZED', 'CANCELLED')),
    counted_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    finalized_at TIMESTAMPTZ,
    has_discrepancy BOOLEAN NOT NULL DEFAULT FALSE,
    total_variance_heads INTEGER NOT NULL DEFAULT 0,
    total_variance_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_counts_date ON bird_stock_counts(count_date DESC);
CREATE INDEX IF NOT EXISTS idx_bird_stock_counts_status ON bird_stock_counts(status);

-- 12. Bird Stock Count Details (System Balance vs Physical Counted Quantities and Weights)
CREATE TABLE IF NOT EXISTS bird_stock_count_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    count_id UUID NOT NULL REFERENCES bird_stock_counts(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    system_heads INTEGER NOT NULL DEFAULT 0,
    system_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    counted_heads INTEGER NOT NULL DEFAULT 0,
    counted_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    variance_heads INTEGER NOT NULL DEFAULT 0,
    variance_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_count_details_count ON bird_stock_count_details(count_id);

-- 13. Bird Stock Adjustments (Approved Corrections, Losses, Mortality, Condemnations, Count Variances)
CREATE TABLE IF NOT EXISTS bird_stock_adjustments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    adjustment_number VARCHAR(50) NOT NULL UNIQUE,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    adjustment_reason VARCHAR(40) NOT NULL CHECK (adjustment_reason IN (
        'LIVE_MORTALITY', 'CONDEMNATION', 'PHYSICAL_COUNT_VARIANCE',
        'SPOILAGE_LOSS', 'WEIGHT_SHRINKAGE', 'HANDOVER_CORRECTION', 'OTHER'
    )),
    heads_adjustment INTEGER NOT NULL DEFAULT 0,
    weight_kg_adjustment NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_APPROVAL' CHECK (status IN ('PENDING_APPROVAL', 'APPROVED', 'REJECTED')),
    reference_count_id UUID REFERENCES bird_stock_counts(id) ON DELETE SET NULL,
    requested_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    approved_at TIMESTAMPTZ,
    approval_comments TEXT,
    reason_details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bird_stock_adjustments_status ON bird_stock_adjustments(status);
CREATE INDEX IF NOT EXISTS idx_bird_stock_adjustments_product ON bird_stock_adjustments(product_id);
CREATE INDEX IF NOT EXISTS idx_bird_stock_adjustments_date ON bird_stock_adjustments(requested_at DESC);

-- 14. Seed Default Bird Stock Products (Live & Dressed Chicken Classifications)
INSERT INTO bird_stock_products (product_code, product_name, stock_category, classification, unit_of_measure, track_heads, track_weight, description)
VALUES
    ('LIVE-BROILER', 'Live Broiler Chicken', 'LIVE_CHICKEN', 'LIVE_BROILER', 'HEADS_AND_KG', TRUE, TRUE, 'Live broiler chickens held in plant receiving/holding pens prior to processing'),
    ('DRS-REG-WHOLE', 'Regular Whole Dressed Chicken', 'DRESSED_CHICKEN', 'REGULAR_WHOLE', 'HEADS_AND_KG', TRUE, TRUE, 'Standard Grade A whole dressed chicken from validated production output'),
    ('DRS-FCB', 'FCB Dressed Chicken', 'DRESSED_CHICKEN', 'FCB', 'HEADS_AND_KG', TRUE, TRUE, 'First Class B (FCB) classified dressed chicken with minor defects'),
    ('DRS-FCC-REC', 'FCC Recovered Parts', 'DRESSED_CHICKEN', 'FCC_RECOVERED', 'KG_AND_PIECES', TRUE, TRUE, 'Approved recovered poultry parts from FCC partial condemnation processing'),
    ('DRS-BYPROD', 'Approved Edible By-Products', 'DRESSED_CHICKEN', 'BY_PRODUCT', 'KG_ONLY', FALSE, TRUE, 'Cleaned edible by-products (gizzards, liver, feet, hearts) approved for custody')
ON CONFLICT (product_code) DO NOTHING;

-- 15. Seed Default Bird Stock Locations
INSERT INTO bird_stock_locations (location_code, location_name, location_type, temperature_zone, capacity_heads, capacity_weight_kg, description)
VALUES
    ('BSC-HOLD-1', 'Live Holding Pen 1', 'LIVE_HOLDING', 'AMBIENT_VENTILATED', 10000, 20000.000, 'Primary live bird holding area for incoming farm deliveries'),
    ('BSC-HOLD-2', 'Live Holding Pen 2', 'LIVE_HOLDING', 'AMBIENT_VENTILATED', 8000, 16000.000, 'Secondary live bird holding area and overflow pen'),
    ('BSC-CHILL-1', 'Main Dressed Chiller 1', 'COLD_STORAGE', 'CHILLED (0°C to 4°C)', 16000, 25000.000, 'Primary chiller receiving validated dressed chicken from production'),
    ('BSC-BLAST-1', 'Blast Freezer', 'COLD_STORAGE', 'BLAST FREEZE (-30°C)', 10000, 18000.000, 'Rapid freezing chamber for dressed chicken and recovered parts'),
    ('BSC-COLD-1', 'Finished Goods Cold Room 1', 'COLD_STORAGE', 'FROZEN (-18°C)', 30000, 50000.000, 'Long-term frozen dressed poultry custody storage'),
    ('BSC-DISP-1', 'Dispatch Staging Bay', 'DISPATCH', 'CHILLED (0°C to 4°C)', 8000, 12000.000, 'Staging bay for authorized customer and distribution truck loading')
ON CONFLICT (location_code) DO NOTHING;
