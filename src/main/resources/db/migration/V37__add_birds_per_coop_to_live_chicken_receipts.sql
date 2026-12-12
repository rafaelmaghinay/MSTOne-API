-- Flyway V37: Add birds_per_coop to live_chicken_receipts

ALTER TABLE live_chicken_receipts
    ADD COLUMN IF NOT EXISTS birds_per_coop INTEGER CHECK (birds_per_coop IS NULL OR birds_per_coop >= 0);
