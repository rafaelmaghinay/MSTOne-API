-- =============================================================================
-- V50: By-Products Tally Sheet Batch Entries
-- Stores individual weighing batch weights per SKU (e.g. Liver: 15 + 15 + 12.36 = 42.36 kg)
-- extracted from "Tally Sheet - By Products" or entered manually for auto-addition.
-- =============================================================================

CREATE TABLE IF NOT EXISTS by_product_tally_entries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL REFERENCES by_product_recovery_reports(id) ON DELETE CASCADE,
    sku_code VARCHAR(50) NOT NULL,
    entry_order INT NOT NULL,
    weight_kg NUMERIC(12, 3) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_bp_tally_entries_report_sku
    ON by_product_tally_entries(report_id, sku_code, entry_order);
