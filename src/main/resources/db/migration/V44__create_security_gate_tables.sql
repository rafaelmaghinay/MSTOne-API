-- ============================================================
-- V44: PREMISES SECURITY GATE QR ACCESS & OFFLINE-SYNC LOGS
-- ============================================================

-- 1. Seed Security Guard role
INSERT INTO roles (role_name, description)
VALUES (
    'Security Guard',
    'Security Guard operating the premises gate QR scanner for employee compound entry and exit'
)
ON CONFLICT (role_name) DO NOTHING;

-- 2. Add separate revocable gate_qr_token (prefixed GATE-) to employees and backfill existing rows
-- Strictly isolated from Plant GMP qr_token (prefixed MSTONE-)
ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS gate_qr_token VARCHAR(64);

UPDATE employees
SET gate_qr_token = 'GATE-' || UPPER(REPLACE(gen_random_uuid()::text, '-', ''))
WHERE gate_qr_token IS NULL OR TRIM(gate_qr_token) = '';

CREATE UNIQUE INDEX IF NOT EXISTS uq_employees_gate_qr_token ON employees (gate_qr_token);

-- 3. Append-only Premises Gate Logs (offline-sync safe via UNIQUE client_event_id)
CREATE TABLE IF NOT EXISTS gate_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_event_id UUID UNIQUE,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    work_date DATE NOT NULL,
    direction VARCHAR(10) NOT NULL CHECK (direction IN ('IN', 'OUT')),
    mode_used VARCHAR(20) NOT NULL DEFAULT 'AUTO' CHECK (mode_used IN ('AUTO', 'MANUAL_OVERRIDE')),
    event_timestamp TIMESTAMPTZ NOT NULL,
    synced_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    was_offline BOOLEAN NOT NULL DEFAULT FALSE,
    scanned_by UUID REFERENCES users(id) ON DELETE SET NULL,
    remarks TEXT,
    is_manually_adjusted BOOLEAN NOT NULL DEFAULT FALSE,
    adjusted_by UUID REFERENCES users(id) ON DELETE SET NULL,
    adjustment_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_gate_logs_employee ON gate_logs (employee_id, event_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_gate_logs_work_date ON gate_logs (work_date);
CREATE INDEX IF NOT EXISTS idx_gate_logs_emp_work_date ON gate_logs (employee_id, work_date);
CREATE INDEX IF NOT EXISTS idx_gate_logs_direction ON gate_logs (direction);
CREATE INDEX IF NOT EXISTS idx_gate_logs_event_ts ON gate_logs (event_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_gate_logs_scanned_by ON gate_logs (scanned_by, event_timestamp DESC);

