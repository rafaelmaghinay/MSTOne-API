-- ============================================================
-- V24: LIVE CHICKEN RECEIVING MODULE (PHASE 2)
-- ============================================================

CREATE TABLE IF NOT EXISTS live_chicken_receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receiving_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE CASCADE,
    supplier_name VARCHAR(150) NOT NULL,
    farm_origin VARCHAR(150),
    plate_number VARCHAR(50) NOT NULL,
    driver_name VARCHAR(100),
    arrival_time TIMESTAMPTZ NOT NULL DEFAULT now(),
    unloading_start TIMESTAMPTZ,
    unloading_end TIMESTAMPTZ,
    delivered_heads INTEGER NOT NULL CHECK (delivered_heads > 0),
    actual_doa INTEGER NOT NULL DEFAULT 0 CHECK (actual_doa >= 0),
    accepted_heads INTEGER NOT NULL CHECK (accepted_heads >= 0),
    actual_daa INTEGER NOT NULL DEFAULT 0 CHECK (actual_daa >= 0),
    available_heads INTEGER NOT NULL CHECK (available_heads >= 0),
    net_live_weight_kg NUMERIC(12, 2) NOT NULL CHECK (net_live_weight_kg > 0),
    average_live_weight_kg NUMERIC(6, 3),
    doa_allowance_rate NUMERIC(8, 6) NOT NULL DEFAULT 0.003300,
    doa_allowance_heads INTEGER NOT NULL DEFAULT 0,
    daa_allowance_rate NUMERIC(8, 6) NOT NULL DEFAULT 0.003300,
    daa_allowance_heads INTEGER NOT NULL DEFAULT 0,
    doa_exceeded BOOLEAN NOT NULL DEFAULT FALSE,
    daa_exceeded BOOLEAN NOT NULL DEFAULT FALSE,
    remarks TEXT,
    received_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_doa_le_delivered CHECK (actual_doa <= delivered_heads),
    CONSTRAINT chk_daa_le_accepted CHECK (actual_daa <= accepted_heads),
    CONSTRAINT chk_accepted_calc CHECK (accepted_heads = delivered_heads - actual_doa),
    CONSTRAINT chk_available_calc CHECK (available_heads = accepted_heads - actual_daa)
);

CREATE INDEX IF NOT EXISTS idx_live_receipts_number ON live_chicken_receipts(receiving_number);
CREATE INDEX IF NOT EXISTS idx_live_receipts_order ON live_chicken_receipts(production_order_id);
CREATE INDEX IF NOT EXISTS idx_live_receipts_supplier ON live_chicken_receipts(supplier_name);
CREATE INDEX IF NOT EXISTS idx_live_receipts_arrival ON live_chicken_receipts(arrival_time);
CREATE INDEX IF NOT EXISTS idx_live_receipts_plate ON live_chicken_receipts(plate_number);
