-- ============================================================
-- V27: DOWNTIME MONITORING (PHASE 4)
-- ============================================================

-- 1. Create production_downtime_categories table
CREATE TABLE IF NOT EXISTS production_downtime_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_code VARCHAR(50) NOT NULL UNIQUE,
    category_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed standard downtime categories
INSERT INTO production_downtime_categories (category_code, category_name, description, display_order)
VALUES
    ('EQUIPMENT_BREAKDOWN', 'Equipment Breakdown', 'Mechanical, pneumatic, electrical, or motor failure on production line', 1),
    ('ELECTRICAL_INTERRUPTION', 'Electrical Interruption', 'Grid power outage, generator transfer, or plant electrical trip', 2),
    ('WATER_INTERRUPTION', 'Water Interruption', 'Water supply pressure drop, pump malfunction, or treatment interruption', 3),
    ('RAW_MATERIAL_SHORTAGE', 'Raw Material Shortage', 'Delay in live bird unloading, truck delivery delay, or staging shortage', 4),
    ('LABOR_SHORTAGE', 'Labor Shortage', 'Crew absenteeism, line station re-assignment, or operator rotation gap', 5),
    ('CLEANING_AND_SANITATION', 'Cleaning and Sanitation', 'Mid-shift washdown, de-feathering basin cleanout, or sanitation pause', 6),
    ('OPERATIONAL_ADJUSTMENT', 'Operational Adjustment', 'Line speed calibration, blade/shackle adjustment, or scalder temperature recalibration', 7),
    ('OTHER', 'Other', 'Unclassified downtime incident or environmental delay', 8)
ON CONFLICT (category_code) DO NOTHING;

-- 2. Create production_downtime_events table
CREATE TABLE IF NOT EXISTS production_downtime_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE CASCADE,
    downtime_category_id UUID NOT NULL REFERENCES production_downtime_categories(id) ON DELETE RESTRICT,
    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ NOT NULL,
    duration_minutes INTEGER NOT NULL CHECK (duration_minutes > 0),
    equipment_affected VARCHAR(150),
    action_taken TEXT,
    description TEXT,
    recorded_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_downtime_time_order CHECK (start_time < end_time)
);

CREATE INDEX IF NOT EXISTS idx_downtime_events_order ON production_downtime_events(production_order_id);
CREATE INDEX IF NOT EXISTS idx_downtime_events_category ON production_downtime_events(downtime_category_id);
CREATE INDEX IF NOT EXISTS idx_downtime_events_start ON production_downtime_events(start_time);
CREATE INDEX IF NOT EXISTS idx_downtime_events_number ON production_downtime_events(event_number);
