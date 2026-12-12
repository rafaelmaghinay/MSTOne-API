-- ============================================================
-- V35: ADD SMALL/UNHANGED BIRDS AND DOA/DAA WEIGHTS
-- Adds small/unhanged birds head count & total kg, plus
-- total kg for DOA and DAA on truck delivery receipts.
-- ============================================================

ALTER TABLE live_chicken_receipts
    ADD COLUMN IF NOT EXISTS doa_weight_kg NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (doa_weight_kg >= 0),
    ADD COLUMN IF NOT EXISTS daa_weight_kg NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (daa_weight_kg >= 0),
    ADD COLUMN IF NOT EXISTS small_unhanged_heads INTEGER NOT NULL DEFAULT 0 CHECK (small_unhanged_heads >= 0),
    ADD COLUMN IF NOT EXISTS small_unhanged_weight_kg NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (small_unhanged_weight_kg >= 0);
