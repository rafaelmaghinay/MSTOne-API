-- ========================================================
-- V15: ADD STATUTORY NUMBERS TO EMPLOYEES
-- SSS Number, TIN, and PhilHealth Number
-- ========================================================

ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS ss_number VARCHAR(30),
    ADD COLUMN IF NOT EXISTS tin VARCHAR(30),
    ADD COLUMN IF NOT EXISTS philhealth_number VARCHAR(30);
