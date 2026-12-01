-- ============================================================
-- V31: FCA & MARINATION MANAGEMENT + PHASE 10 ERP INTEGRATION
-- ============================================================

-- 1. Expand Bird Stock Custody CHECK constraints to support FCA_MARINATED, HOLDING_ROOM, FCA_HANDOVER, MARINATION_RELEASE
ALTER TABLE bird_stock_products DROP CONSTRAINT IF EXISTS bird_stock_products_stock_category_check;
ALTER TABLE bird_stock_products ADD CONSTRAINT bird_stock_products_stock_category_check
    CHECK (stock_category IN ('LIVE_CHICKEN', 'DRESSED_CHICKEN', 'FCA_MARINATED'));

ALTER TABLE bird_stock_locations DROP CONSTRAINT IF EXISTS bird_stock_locations_location_type_check;
ALTER TABLE bird_stock_locations ADD CONSTRAINT bird_stock_locations_location_type_check
    CHECK (location_type IN ('LIVE_HOLDING', 'COLD_STORAGE', 'HOLDING_ROOM', 'DISPATCH'));

ALTER TABLE bird_stock_receipts DROP CONSTRAINT IF EXISTS bird_stock_receipts_receipt_type_check;
ALTER TABLE bird_stock_receipts ADD CONSTRAINT bird_stock_receipts_receipt_type_check
    CHECK (receipt_type IN ('PRODUCTION_HANDOVER', 'FCA_HANDOVER', 'LIVE_DELIVERY', 'OPENING_BALANCE', 'EXTERNAL_SOURCE'));

ALTER TABLE bird_stock_releases DROP CONSTRAINT IF EXISTS bird_stock_releases_release_type_check;
ALTER TABLE bird_stock_releases ADD CONSTRAINT bird_stock_releases_release_type_check
    CHECK (release_type IN ('ISSUE_TO_PRODUCTION', 'CUSTOMER_DISPATCH', 'MARINATION_RELEASE', 'QA_SAMPLE', 'OTHER_RELEASE'));

ALTER TABLE bird_stock_counts DROP CONSTRAINT IF EXISTS bird_stock_counts_stock_category_check;
ALTER TABLE bird_stock_counts ADD CONSTRAINT bird_stock_counts_stock_category_check
    CHECK (stock_category IN ('ALL', 'LIVE_CHICKEN', 'DRESSED_CHICKEN', 'FCA_MARINATED'));

-- 2. Phase 10C: Link Production Live Chicken Receiving to Bird Stock Custody Release (prevents double-receiving)
ALTER TABLE live_chicken_receipts
    ADD COLUMN IF NOT EXISTS bird_stock_release_id UUID REFERENCES bird_stock_releases(id) ON DELETE SET NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_live_chicken_receipts_custody_release
    ON live_chicken_receipts(bird_stock_release_id)
    WHERE bird_stock_release_id IS NOT NULL;

-- 3. Phase 10E: FCA Allocations / Disposition Records (Production -> Custody Holding Room)
CREATE TABLE IF NOT EXISTS fca_allocations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    allocation_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE RESTRICT,
    allocation_date DATE NOT NULL DEFAULT CURRENT_DATE,
    destination VARCHAR(30) NOT NULL CHECK (destination IN ('DIRECT_DISPATCH', 'MARINATION')),
    fca_heads INTEGER NOT NULL DEFAULT 0 CHECK (fca_heads >= 0),
    fca_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000 CHECK (fca_weight_kg >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'HANDED_OVER' CHECK (status IN ('PENDING_HANDOVER', 'HANDED_OVER', 'CONFIRMED_IN_CUSTODY', 'CANCELLED')),
    handover_receipt_id UUID REFERENCES bird_stock_receipts(id) ON DELETE SET NULL,
    holding_location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    recorded_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_fca_allocations_order ON fca_allocations(production_order_id);
CREATE INDEX IF NOT EXISTS idx_fca_allocations_dest ON fca_allocations(destination);
CREATE INDEX IF NOT EXISTS idx_fca_allocations_date ON fca_allocations(allocation_date DESC);

-- 4. Phase 10E: Marination Batches (Curing Timer, Traceability, Early-Release Controls)
CREATE TABLE IF NOT EXISTS marination_batches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID REFERENCES production_orders(id) ON DELETE SET NULL,
    fca_allocation_id UUID REFERENCES fca_allocations(id) ON DELETE SET NULL,
    handover_receipt_id UUID REFERENCES bird_stock_receipts(id) ON DELETE SET NULL,
    product_id UUID NOT NULL REFERENCES bird_stock_products(id) ON DELETE RESTRICT,
    location_id UUID NOT NULL REFERENCES bird_stock_locations(id) ON DELETE RESTRICT,
    marination_method VARCHAR(40) NOT NULL CHECK (marination_method IN ('TUMBLER_PREPARATION', 'RUBBED_MARINATION')),
    curing_duration_hours INTEGER NOT NULL CHECK (curing_duration_hours > 0),
    next_process VARCHAR(100) NOT NULL,
    initial_heads INTEGER NOT NULL DEFAULT 0 CHECK (initial_heads >= 0),
    initial_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000 CHECK (initial_weight_kg >= 0),
    released_heads INTEGER,
    released_weight_kg NUMERIC(12, 3),
    discrepancy_heads INTEGER NOT NULL DEFAULT 0,
    discrepancy_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED' CHECK (status IN ('CREATED', 'CURING', 'READY_FOR_RELEASE', 'RELEASED', 'CANCELLED')),
    curing_started_at TIMESTAMPTZ,
    required_completion_at TIMESTAMPTZ,
    curing_completed_at TIMESTAMPTZ,
    released_at TIMESTAMPTZ,
    is_early_release BOOLEAN NOT NULL DEFAULT FALSE,
    early_release_reason TEXT,
    early_release_authorized_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    release_destination VARCHAR(150),
    nearly_complete_notified BOOLEAN NOT NULL DEFAULT FALSE,
    completed_notified BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    released_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_marination_batches_status ON marination_batches(status);
CREATE INDEX IF NOT EXISTS idx_marination_batches_order ON marination_batches(production_order_id);
CREATE INDEX IF NOT EXISTS idx_marination_batches_completion ON marination_batches(required_completion_at);

-- 5. Phase 10E: Holding-Room Temperature & Food-Safety Monitoring Checks
CREATE TABLE IF NOT EXISTS marination_monitoring_checks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id UUID NOT NULL REFERENCES marination_batches(id) ON DELETE CASCADE,
    check_type VARCHAR(50) NOT NULL DEFAULT 'HOLDING_ROOM_TEMP',
    holding_room_temp_c NUMERIC(5, 2),
    product_core_temp_c NUMERIC(5, 2),
    is_within_spec BOOLEAN NOT NULL DEFAULT TRUE,
    checked_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_marination_checks_batch ON marination_monitoring_checks(batch_id);
CREATE INDEX IF NOT EXISTS idx_marination_checks_time ON marination_monitoring_checks(checked_at DESC);

-- 6. Seed FCA Products & Holding Rooms
INSERT INTO bird_stock_products (product_code, product_name, stock_category, classification, unit_of_measure, track_heads, track_weight, description)
VALUES
    ('FCA-DIRECT-DISP', 'FCA Chicken (Direct Dispatch)', 'FCA_MARINATED', 'FCA_DIRECT_DISPATCH', 'HEADS_AND_KG', TRUE, TRUE, 'FCA chickens assigned for holding room staging and direct dispatch'),
    ('FCA-MARINATION', 'FCA Chicken (Marination / Further Processing)', 'FCA_MARINATED', 'FCA_MARINATION', 'HEADS_AND_KG', TRUE, TRUE, 'FCA chickens assigned for curing and marination further processing')
ON CONFLICT (product_code) DO NOTHING;

INSERT INTO bird_stock_locations (location_code, location_name, location_type, temperature_zone, capacity_heads, capacity_weight_kg, description)
VALUES
    ('BSC-FCA-HOLD-1', 'FCA Direct Dispatch Holding Room', 'HOLDING_ROOM', 'CHILLED (0°C to 4°C)', 6000, 10000.000, 'Temperature-controlled holding room for FCA chickens staged for direct dispatch'),
    ('BSC-MAR-HOLD-1', 'Marination Curing Holding Room', 'HOLDING_ROOM', 'CHILLED (0°C to 4°C)', 8000, 14000.000, 'Temperature-controlled holding room for FCA chickens undergoing 6h tumbler prep or 8h rubbed marination curing')
ON CONFLICT (location_code) DO NOTHING;
