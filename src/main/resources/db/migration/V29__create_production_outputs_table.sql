-- ============================================================
-- V29: DAILY PRODUCTION OUTPUT MODULE (PHASE 6)
-- ============================================================

CREATE TABLE IF NOT EXISTS production_outputs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    output_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL UNIQUE REFERENCES production_orders(id) ON DELETE CASCADE,
    heads_processed INTEGER NOT NULL CHECK (heads_processed >= 0),
    live_weight_processed_kg NUMERIC(12, 3) NOT NULL CHECK (live_weight_processed_kg >= 0),
    dressed_weight_kg NUMERIC(12, 3) NOT NULL CHECK (dressed_weight_kg >= 0),
    regular_whole_heads INTEGER NOT NULL CHECK (regular_whole_heads >= 0),
    regular_whole_weight_kg NUMERIC(12, 3) NOT NULL CHECK (regular_whole_weight_kg >= 0),
    fcb_heads INTEGER NOT NULL DEFAULT 0 CHECK (fcb_heads >= 0),
    fcb_weight_kg NUMERIC(12, 3) DEFAULT 0.000 CHECK (fcb_weight_kg >= 0),
    fcc_heads INTEGER NOT NULL DEFAULT 0 CHECK (fcc_heads >= 0),
    fcc_recovered_weight_kg NUMERIC(12, 3) DEFAULT 0.000 CHECK (fcc_recovered_weight_kg >= 0),
    fcc_condemned_weight_kg NUMERIC(12, 3) DEFAULT 0.000 CHECK (fcc_condemned_weight_kg >= 0),
    fully_condemned_heads INTEGER NOT NULL DEFAULT 0 CHECK (fully_condemned_heads >= 0),
    fully_condemned_weight_kg NUMERIC(12, 3) DEFAULT 0.000 CHECK (fully_condemned_weight_kg >= 0),
    dressing_yield_percent NUMERIC(6, 2) NOT NULL DEFAULT 0.00,
    saleable_product_yield_percent NUMERIC(6, 2) NOT NULL DEFAULT 0.00,
    is_reconciled BOOLEAN NOT NULL DEFAULT FALSE,
    reconciliation_variance_heads INTEGER NOT NULL DEFAULT 0,
    remarks TEXT,
    recorded_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_prod_output_order ON production_outputs(production_order_id);
CREATE INDEX IF NOT EXISTS idx_prod_output_number ON production_outputs(output_number);
CREATE INDEX IF NOT EXISTS idx_prod_output_recorded_by ON production_outputs(recorded_by);
CREATE INDEX IF NOT EXISTS idx_prod_output_recorded_at ON production_outputs(recorded_at);
