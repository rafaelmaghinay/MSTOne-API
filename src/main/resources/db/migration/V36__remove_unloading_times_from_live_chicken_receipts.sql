-- Flyway V36: Remove unloading_start and unloading_end from live_chicken_receipts

ALTER TABLE live_chicken_receipts
    DROP COLUMN IF EXISTS unloading_start,
    DROP COLUMN IF EXISTS unloading_end;
