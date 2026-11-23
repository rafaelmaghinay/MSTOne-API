-- 1. Create user_employees mapping table
CREATE TABLE IF NOT EXISTS user_employees (
    user_id UUID PRIMARY KEY
        REFERENCES users(id) ON DELETE CASCADE,

    employee_id UUID NOT NULL UNIQUE
        REFERENCES employees(id) ON DELETE CASCADE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS user_employees_employee_idx
    ON user_employees (employee_id);

-- 2. Ensure annual_days (from V1) is nullable to support modern schema
ALTER TABLE leave_types
    ALTER COLUMN annual_days DROP NOT NULL;

-- 3. Seed / configure standard company leave policies:
-- 5 vacation days per year (7 calendar days advance notice)
-- 5 sick days per year (no advance notice required)
INSERT INTO leave_types (code, name, description, default_entitlement, requires_advance_notice, advance_notice_days, requires_document, is_paid, is_active)
VALUES 
    ('VACATION', 'Vacation Leave', 'Annual vacation leave (5 days per year, 7 calendar days advance notice)', 5.00, TRUE, 7, FALSE, TRUE, TRUE),
    ('SICK', 'Sick Leave', 'Annual sick leave (5 days per year, retrospective applications supported)', 5.00, FALSE, 0, FALSE, TRUE, TRUE),
    ('EMERGENCY', 'Emergency Leave', 'Emergency leave for unforeseen urgent personal circumstances', 0.00, FALSE, 0, FALSE, TRUE, TRUE),
    ('UNPAID', 'Leave Without Pay', 'Unpaid time off when leave credits are unavailable', 0.00, FALSE, 0, FALSE, FALSE, TRUE)
ON CONFLICT (name) DO UPDATE 
SET code = EXCLUDED.code,
    description = EXCLUDED.description,
    default_entitlement = EXCLUDED.default_entitlement,
    requires_advance_notice = EXCLUDED.requires_advance_notice,
    advance_notice_days = EXCLUDED.advance_notice_days,
    requires_document = EXCLUDED.requires_document,
    is_paid = EXCLUDED.is_paid,
    is_active = EXCLUDED.is_active,
    updated_at = now();
