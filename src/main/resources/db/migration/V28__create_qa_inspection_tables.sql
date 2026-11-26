-- ============================================================
-- V28: QA INSPECTION & CLASSIFICATION MODULE (PHASE 5)
-- ============================================================

-- 1. Create qa_defect_reasons table
CREATE TABLE IF NOT EXISTS qa_defect_reasons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reason_code VARCHAR(30) NOT NULL UNIQUE,
    reason_name VARCHAR(150) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed the 12 master defect reasons
INSERT INTO qa_defect_reasons (reason_code, reason_name, description, display_order)
VALUES
    ('QA-001', 'Disjointed / Broken Bones with Hematoma', 'Fractured or dislocated bones accompanied by blood extravasation/hematoma', 1),
    ('QA-002', 'Cuts and Tears', 'Skin or muscle lacerations, tears, or machine cutting damages', 2),
    ('QA-003', 'Severely Emaciated', 'Abnormal muscle wasting, thin carcass, lack of fat deposit', 3),
    ('QA-004', 'Skin Nodules', 'Cutaneous lesions, nodules, bumps, or infectious skin conditions', 4),
    ('QA-005', 'Breast Blisters', 'Sternal bursitis, blister fluid, or inflammation on keel bone', 5),
    ('QA-006', 'Ammonia Burn', 'Hock burns, contact dermatitis, or chemical irritation from litter ammonia', 6),
    ('QA-007', 'Bile Stain', 'Gallbladder rupture or green/yellow bile discoloration on liver or breast', 7),
    ('QA-008', 'Scratching', 'Deep cutaneous scratches, claw marks, or scabs on back/thighs', 8),
    ('QA-009', 'Abscess', 'Localized purulent lesions, inflammatory exudates, or pockets', 9),
    ('QA-010', 'Underbled', 'Improper bleeding cut resulting in engorged blood vessels and dark red carcass', 10),
    ('QA-011', 'Cannibalism', 'Pecking damage, vent pecking trauma, or tissue loss caused by birds', 11),
    ('QA-012', 'Hematoma', 'Severe bruising, subcutaneous blood clots, or contusions', 12)
ON CONFLICT (reason_code) DO NOTHING;

-- 2. Create production_allowance_settings table with FCB at 4% (0.04) and FCC at 1% (0.01)
CREATE TABLE IF NOT EXISTS production_allowance_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    allowance_type VARCHAR(50) NOT NULL UNIQUE,
    rate NUMERIC(8, 6) NOT NULL,
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO production_allowance_settings (allowance_type, rate, description)
VALUES
    ('DOA', 0.003300, 'Dead on Arrival allowance rate (0.33% of delivered heads)'),
    ('DAA', 0.003300, 'Dead After Arrival allowance rate (0.33% of accepted heads)'),
    ('FCB', 0.040000, 'Defective whole chicken allowance rate (4.0% of daily processed heads)'),
    ('FCC', 0.010000, 'Parts recovery chicken allowance rate (1.0% of daily processed heads)')
ON CONFLICT (allowance_type) DO UPDATE SET rate = EXCLUDED.rate, description = EXCLUDED.description;

-- 3. Create production_qa_inspections table
CREATE TABLE IF NOT EXISTS production_qa_inspections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    inspection_number VARCHAR(50) NOT NULL UNIQUE,
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE CASCADE,
    disposition VARCHAR(30) NOT NULL CHECK (disposition IN ('FCB', 'FCC', 'FULLY_CONDEMNED')),
    affected_heads INTEGER NOT NULL CHECK (affected_heads > 0),
    fcb_allowance_rate NUMERIC(8, 6) NOT NULL DEFAULT 0.040000,
    fcb_allowance_heads INTEGER NOT NULL DEFAULT 0,
    fcc_allowance_rate NUMERIC(8, 6) NOT NULL DEFAULT 0.010000,
    fcc_allowance_heads INTEGER NOT NULL DEFAULT 0,
    recovered_parts_weight_kg NUMERIC(12, 3),
    condemned_parts_weight_kg NUMERIC(12, 3),
    fully_condemned_weight_kg NUMERIC(12, 3),
    remarks TEXT,
    inspected_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    inspected_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_qa_inspections_order ON production_qa_inspections(production_order_id);
CREATE INDEX IF NOT EXISTS idx_qa_inspections_disposition ON production_qa_inspections(disposition);
CREATE INDEX IF NOT EXISTS idx_qa_inspections_number ON production_qa_inspections(inspection_number);
CREATE INDEX IF NOT EXISTS idx_qa_inspections_date ON production_qa_inspections(inspected_at);

-- 4. Create production_qa_inspection_reasons table (supports multiple defect reasons per inspection batch)
CREATE TABLE IF NOT EXISTS production_qa_inspection_reasons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    inspection_id UUID NOT NULL REFERENCES production_qa_inspections(id) ON DELETE CASCADE,
    defect_reason_id UUID NOT NULL REFERENCES qa_defect_reasons(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_inspection_defect UNIQUE (inspection_id, defect_reason_id)
);

CREATE INDEX IF NOT EXISTS idx_qa_reason_inspection ON production_qa_inspection_reasons(inspection_id);
CREATE INDEX IF NOT EXISTS idx_qa_reason_defect ON production_qa_inspection_reasons(defect_reason_id);

-- 5. Create production_fcc_recovery_details table (breakdown of recovered chicken parts)
CREATE TABLE IF NOT EXISTS production_fcc_recovery_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    inspection_id UUID NOT NULL REFERENCES production_qa_inspections(id) ON DELETE CASCADE,
    part_name VARCHAR(100) NOT NULL,
    weight_kg NUMERIC(10, 3) NOT NULL CHECK (weight_kg >= 0),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_fcc_recovery_inspection ON production_fcc_recovery_details(inspection_id);
