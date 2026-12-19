-- =============================================================================
-- V49: By-Product Recovery Yield Report (MSTFP PRODUCTION-006)
-- Stores per-production-order by-product weights (15 standard SKUs) and
-- automatically calculates Recovery % = (SKU Kilos / Order Total Net Live Weight) * 100.
-- =============================================================================

CREATE TABLE IF NOT EXISTS by_product_recovery_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL UNIQUE REFERENCES production_orders(id) ON DELETE CASCADE,
    report_date DATE NOT NULL,
    total_net_live_weight_kg NUMERIC(12, 3) NOT NULL DEFAULT 0,
    total_by_product_kilos NUMERIC(12, 3) NOT NULL DEFAULT 0,
    total_recovery_percent NUMERIC(7, 2) NOT NULL DEFAULT 0,
    prepared_by_name VARCHAR(150),
    verified_by_name VARCHAR(150),
    remarks TEXT,
    recorded_by UUID REFERENCES employees(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS by_product_recovery_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL REFERENCES by_product_recovery_reports(id) ON DELETE CASCADE,
    sku_order INT NOT NULL,
    sku_code VARCHAR(50) NOT NULL,
    sku_label VARCHAR(100) NOT NULL,
    kilos NUMERIC(12, 3),
    recovery_percent NUMERIC(7, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_bpr_reports_order_id ON by_product_recovery_reports(production_order_id);
CREATE INDEX IF NOT EXISTS idx_bpr_reports_date ON by_product_recovery_reports(report_date);
CREATE INDEX IF NOT EXISTS idx_bpr_items_report_order ON by_product_recovery_items(report_id, sku_order);
