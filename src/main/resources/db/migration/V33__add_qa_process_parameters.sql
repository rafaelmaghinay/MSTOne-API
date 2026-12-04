-- ============================================================
-- V33: ADD PROCESS PARAMETERS TO QA INSPECTIONS
-- Records conveyor speed, scalder temperature, and stunner voltage
-- alongside FCB/FCC/condemnation defect inspections.
-- ============================================================

ALTER TABLE production_qa_inspections
    ADD COLUMN IF NOT EXISTS conveyor_speed NUMERIC(10, 2) CHECK (conveyor_speed IS NULL OR conveyor_speed >= 0),
    ADD COLUMN IF NOT EXISTS scalder_temperature NUMERIC(6, 2),
    ADD COLUMN IF NOT EXISTS stunner_voltage NUMERIC(8, 2) CHECK (stunner_voltage IS NULL OR stunner_voltage >= 0);
