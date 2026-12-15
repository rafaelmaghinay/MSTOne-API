-- ============================================================
-- V41: QR CODE ATTENDANCE & GMP HYGIENE CHECKER
-- ============================================================

-- 1. Seed GMP Checker role
INSERT INTO roles (role_name, description)
VALUES (
    'GMP Checker',
    'GMP Checker operating the QR attendance scanner and conducting entry hygiene inspections'
)
ON CONFLICT (role_name) DO NOTHING;

-- 2. Add revocable opaque qr_token to employees and backfill existing employees
ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS qr_token VARCHAR(64);

UPDATE employees
SET qr_token = 'MSTONE-' || UPPER(REPLACE(gen_random_uuid()::text, '-', ''))
WHERE qr_token IS NULL OR TRIM(qr_token) = '';

CREATE UNIQUE INDEX IF NOT EXISTS uq_employees_qr_token ON employees (qr_token);

-- 3. Configurable GMP hygiene checklist items
CREATE TABLE IF NOT EXISTS gmp_checklist_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    label VARCHAR(120) NOT NULL,
    description TEXT,
    display_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO gmp_checklist_items (code, label, description, display_order, is_active)
VALUES
    ('HAIRNET', 'Hairnet / Cap', 'Hairnet or head cap properly worn covering all hair', 1, TRUE),
    ('FACE_MASK', 'Face Mask', 'Clean face mask properly worn covering nose and mouth', 2, TRUE),
    ('CLEAN_UNIFORM', 'Clean Uniform / Apron', 'Clean plant uniform and apron worn properly', 3, TRUE),
    ('BOOTS_FOOTBATH', 'Boots / Footbath', 'Sanitized plant boots passed through footbath', 4, TRUE),
    ('NO_JEWELRY', 'No Jewelry / Watch', 'No rings, earrings, necklaces, watches, or loose accessories', 5, TRUE),
    ('NAILS_HANDS', 'Nails & Handwashing', 'Trimmed, clean nails without polish and hands sanitized', 6, TRUE),
    ('HEALTH_NO_WOUNDS', 'Health / No Open Wounds', 'No uncovered wounds, cuts, or visible illness symptoms', 7, TRUE),
    ('OTHER', 'Other GMP Issue', 'Other hygiene or GMP observation (specify in remarks)', 99, TRUE)
ON CONFLICT (code) DO NOTHING;

-- 4. Daily employee attendance records (1 row per employee per shift, night-shift ready)
CREATE TABLE IF NOT EXISTS daily_attendances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    work_date DATE NOT NULL,
    time_in TIMESTAMPTZ NOT NULL,
    time_out TIMESTAMPTZ,
    total_break_minutes INTEGER NOT NULL DEFAULT 0 CHECK (total_break_minutes >= 0),
    total_worked_minutes INTEGER CHECK (total_worked_minutes IS NULL OR total_worked_minutes >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'PRESENT' CHECK (status IN ('PRESENT', 'ON_BREAK', 'COMPLETED', 'INCOMPLETE')),
    gmp_status VARCHAR(20) NOT NULL DEFAULT 'PASSED' CHECK (gmp_status IN ('PASSED', 'FLAGGED', 'DENIED')),
    gmp_remarks TEXT,
    checked_in_by UUID REFERENCES users(id) ON DELETE SET NULL,
    checked_out_by UUID REFERENCES users(id) ON DELETE SET NULL,
    is_manually_adjusted BOOLEAN NOT NULL DEFAULT FALSE,
    adjusted_by UUID REFERENCES users(id) ON DELETE SET NULL,
    adjustment_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_daily_att_employee ON daily_attendances (employee_id);
CREATE INDEX IF NOT EXISTS idx_daily_att_work_date ON daily_attendances (work_date);
CREATE INDEX IF NOT EXISTS idx_daily_att_emp_date ON daily_attendances (employee_id, work_date);
CREATE INDEX IF NOT EXISTS idx_daily_att_status ON daily_attendances (status);
CREATE INDEX IF NOT EXISTS idx_daily_att_gmp_status ON daily_attendances (gmp_status);
CREATE INDEX IF NOT EXISTS idx_daily_att_open_shift ON daily_attendances (employee_id, time_in DESC) WHERE time_out IS NULL;

-- 5. Optional breaks per shift (supports 0, 1, or multiple breaks)
CREATE TABLE IF NOT EXISTS attendance_breaks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES daily_attendances(id) ON DELETE CASCADE,
    break_out TIMESTAMPTZ NOT NULL,
    break_in TIMESTAMPTZ,
    duration_minutes INTEGER CHECK (duration_minutes IS NULL OR duration_minutes >= 0),
    checked_out_by UUID REFERENCES users(id) ON DELETE SET NULL,
    checked_in_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_att_breaks_attendance ON attendance_breaks (attendance_id, break_out ASC);

-- 6. Immutable scan & GMP compliance audit log
CREATE TABLE IF NOT EXISTS attendance_scan_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    attendance_id UUID REFERENCES daily_attendances(id) ON DELETE SET NULL,
    scan_type VARCHAR(30) NOT NULL CHECK (scan_type IN ('TIME_IN', 'BREAK_OUT', 'BREAK_IN', 'TIME_OUT')),
    mode_used VARCHAR(20) NOT NULL DEFAULT 'AUTO' CHECK (mode_used IN ('AUTO', 'MANUAL_OVERRIDE')),
    scanned_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    scanned_by UUID REFERENCES users(id) ON DELETE SET NULL,
    gmp_status VARCHAR(20) CHECK (gmp_status IS NULL OR gmp_status IN ('PASSED', 'FLAGGED', 'DENIED')),
    gmp_failed_items TEXT,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_att_logs_employee ON attendance_scan_logs (employee_id, scanned_at DESC);
CREATE INDEX IF NOT EXISTS idx_att_logs_attendance ON attendance_scan_logs (attendance_id, scanned_at ASC);
CREATE INDEX IF NOT EXISTS idx_att_logs_scanned_by ON attendance_scan_logs (scanned_by, scanned_at DESC);
