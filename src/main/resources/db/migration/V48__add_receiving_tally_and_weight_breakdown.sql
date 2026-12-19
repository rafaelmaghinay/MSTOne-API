-- =============================================================================
-- V48: Live Chicken Receiving — Birds Tally Sheet Rows, Actual Coops Tare Rows,
--      and Gross/Tare/Net Weight Breakdown Columns for Handwriting OCR
-- =============================================================================

ALTER TABLE live_chicken_receipts
    ADD COLUMN IF NOT EXISTS actual_coops_count INTEGER,
    ADD COLUMN IF NOT EXISTS gross_weight_kg DECIMAL(12, 2),
    ADD COLUMN IF NOT EXISTS total_actual_coops_weight_kg DECIMAL(12, 2),
    ADD COLUMN IF NOT EXISTS gross_net_weight_kg DECIMAL(12, 2),
    ADD COLUMN IF NOT EXISTS weighing_finished_time TIMESTAMP,
    ADD COLUMN IF NOT EXISTS hanging_finished_time TIMESTAMP;

CREATE TABLE IF NOT EXISTS live_chicken_receipt_tally_rows (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_id          UUID NOT NULL REFERENCES live_chicken_receipts(id) ON DELETE CASCADE,
    row_order           INTEGER NOT NULL,
    column_group        INTEGER NOT NULL DEFAULT 1,
    coops_count         INTEGER NOT NULL DEFAULT 0,
    coops_carried_down  BOOLEAN NOT NULL DEFAULT FALSE,
    heads_count         INTEGER NOT NULL DEFAULT 0,
    gross_weight_kg     DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_lcr_tally_rows_receipt
    ON live_chicken_receipt_tally_rows (receipt_id, row_order);

CREATE TABLE IF NOT EXISTS live_chicken_receipt_tare_rows (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_id              UUID NOT NULL REFERENCES live_chicken_receipts(id) ON DELETE CASCADE,
    row_order               INTEGER NOT NULL,
    actual_coop_weight_kg   DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_lcr_tare_rows_receipt
    ON live_chicken_receipt_tare_rows (receipt_id, row_order);
