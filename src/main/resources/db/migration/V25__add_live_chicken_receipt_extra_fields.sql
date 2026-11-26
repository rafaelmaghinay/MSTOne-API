-- ============================================================
-- V25: ADD EXTENDED TRUCK RECEIVING DETAILS
-- Truck seal number, helpers, trucking company, coops,
-- broiler age, pen number, sex, and building
-- ============================================================

ALTER TABLE live_chicken_receipts
    ADD COLUMN IF NOT EXISTS truck_seal_number VARCHAR(100),
    ADD COLUMN IF NOT EXISTS trucking_company VARCHAR(150),
    ADD COLUMN IF NOT EXISTS helper_1 VARCHAR(100),
    ADD COLUMN IF NOT EXISTS helper_2 VARCHAR(100),
    ADD COLUMN IF NOT EXISTS total_coops INTEGER CHECK (total_coops IS NULL OR total_coops >= 0),
    ADD COLUMN IF NOT EXISTS broiler_age INTEGER CHECK (broiler_age IS NULL OR broiler_age > 0),
    ADD COLUMN IF NOT EXISTS building VARCHAR(100),
    ADD COLUMN IF NOT EXISTS pen_number VARCHAR(50),
    ADD COLUMN IF NOT EXISTS sex VARCHAR(10) CHECK (sex IS NULL OR sex IN ('M', 'F', 'M/F'));
