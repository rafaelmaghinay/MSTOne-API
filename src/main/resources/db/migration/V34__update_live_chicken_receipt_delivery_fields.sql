-- ============================================================
-- V34: UPDATE TRUCK DELIVERY RECEIPT FIELDS
-- Removes building and adds trip number, broiler withdrawal
-- count, broiler address, hauling/processing timestamps, and
-- number of harvesters.
-- ============================================================

ALTER TABLE live_chicken_receipts
    DROP COLUMN IF EXISTS building,
    ADD COLUMN IF NOT EXISTS trip_number VARCHAR(100),
    ADD COLUMN IF NOT EXISTS heads_withdrawn_from_broiler INTEGER CHECK (heads_withdrawn_from_broiler IS NULL OR heads_withdrawn_from_broiler >= 0),
    ADD COLUMN IF NOT EXISTS broiler_address TEXT,
    ADD COLUMN IF NOT EXISTS feeds_withdrawal_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS bavi_departure_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS farm_arrival_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS loading_start_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS loading_end_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS farm_departure_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS bavi_arrival_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS weighing_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS hanging_time TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS number_of_harvesters INTEGER CHECK (number_of_harvesters IS NULL OR number_of_harvesters >= 0);
