-- 1. Enhance leave_types table
ALTER TABLE leave_types
    ADD COLUMN IF NOT EXISTS code VARCHAR(30),
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS default_entitlement NUMERIC(5, 2),
    ADD COLUMN IF NOT EXISTS requires_advance_notice BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS advance_notice_days INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS requires_document BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_paid BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

ALTER TABLE leave_types
    ALTER COLUMN name TYPE VARCHAR(100);

-- Make code unique if not null
CREATE UNIQUE INDEX IF NOT EXISTS leave_types_code_unique_idx
    ON leave_types (code)
    WHERE code IS NOT NULL;

-- 2. Enhance leave_requests table
ALTER TABLE leave_requests
    ADD COLUMN IF NOT EXISTS request_number VARCHAR(40),
    ADD COLUMN IF NOT EXISTS requested_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    ADD COLUMN IF NOT EXISTS submitted_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS cancellation_reason TEXT,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

ALTER TABLE leave_requests
    DROP CONSTRAINT IF EXISTS leave_requests_status_check;

CREATE UNIQUE INDEX IF NOT EXISTS leave_requests_request_number_idx
    ON leave_requests (request_number)
    WHERE request_number IS NOT NULL;

-- 3. Create leave_balances table
CREATE TABLE IF NOT EXISTS leave_balances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    leave_type_id UUID NOT NULL REFERENCES leave_types(id) ON DELETE CASCADE,
    leave_year INTEGER NOT NULL,
    entitled_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    used_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    reserved_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    adjustment_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT leave_balances_unique_year UNIQUE (employee_id, leave_type_id, leave_year)
);

CREATE INDEX IF NOT EXISTS leave_balances_employee_year_idx
    ON leave_balances (employee_id, leave_year);

-- 4. Create leave_approvals table
CREATE TABLE IF NOT EXISTS leave_approvals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    leave_request_id UUID NOT NULL REFERENCES leave_requests(id) ON DELETE CASCADE,
    approver_id UUID NOT NULL REFERENCES employees(id),
    approval_stage VARCHAR(30) NOT NULL,
    decision VARCHAR(30) NOT NULL,
    remarks TEXT,
    decided_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS leave_approvals_request_idx
    ON leave_approvals (leave_request_id);
CREATE INDEX IF NOT EXISTS leave_approvals_approver_idx
    ON leave_approvals (approver_id);

-- 5. Create leave_transactions table
CREATE TABLE IF NOT EXISTS leave_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    leave_type_id UUID NOT NULL REFERENCES leave_types(id),
    leave_request_id UUID REFERENCES leave_requests(id) ON DELETE SET NULL,
    transaction_type VARCHAR(30) NOT NULL,
    days NUMERIC(5, 2) NOT NULL,
    remarks TEXT,
    created_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS leave_transactions_employee_idx
    ON leave_transactions (employee_id);
CREATE INDEX IF NOT EXISTS leave_transactions_request_idx
    ON leave_transactions (leave_request_id);

-- 6. Create leave_history table
CREATE TABLE IF NOT EXISTS leave_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    leave_request_id UUID NOT NULL REFERENCES leave_requests(id) ON DELETE CASCADE,
    performed_by UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS leave_history_request_idx
    ON leave_history (leave_request_id);
