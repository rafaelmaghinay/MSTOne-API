-- ============================================================
-- V21: ROLE-BASED NOTIFICATIONS SYSTEM
-- ============================================================

-- 1. Ensure standard roles exist in roles table
INSERT INTO roles (role_name, description)
VALUES 
    ('CEO', 'Chief Executive Officer with executive approval rights and critical alerts'),
    ('COO', 'Chief Operating Officer with operations, transfer and inventory oversight'),
    ('HR', 'Human Resources Officer with leave and personnel management rights'),
    ('Supervisor', 'Departmental Supervisor with Stage 1 approval and issuance oversight'),
    ('Inventory', 'Warehouse & Inventory Custodian with stock receiving, issuance, returns, transfers and adjustment rights'),
    ('Finance', 'Finance & Accounting Officer with valuation, PO and expenditure oversight')
ON CONFLICT (role_name) DO NOTHING;

-- 2. Create notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_employee_id UUID REFERENCES employees(id) ON DELETE CASCADE,
    target_role VARCHAR(50), -- e.g. 'CEO', 'COO', 'HR', 'SUPERVISOR', 'INVENTORY', 'FINANCE', or NULL if strictly personal
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL, -- e.g. 'LEAVE_REQUEST', 'LEAVE_APPROVAL', 'STOCK_ALERT', 'STOCK_RECEIVING', 'STOCK_ISSUANCE', 'STOCK_RETURN', 'STOCK_ADJUSTMENT', 'GENERAL'
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    action_url VARCHAR(255),
    reference_id VARCHAR(100),
    reference_type VARCHAR(50),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID REFERENCES employees(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_employee_id ON notifications(recipient_employee_id);
CREATE INDEX IF NOT EXISTS idx_notifications_target_role ON notifications(target_role);
CREATE INDEX IF NOT EXISTS idx_notifications_created_at ON notifications(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_notifications_type ON notifications(notification_type);
CREATE INDEX IF NOT EXISTS idx_notifications_is_read ON notifications(is_read);

-- 3. Create notification_reads table for per-user read tracking of role-broadcasted notifications
CREATE TABLE IF NOT EXISTS notification_reads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    notification_id UUID NOT NULL REFERENCES notifications(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    read_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_notification_employee_read UNIQUE (notification_id, employee_id)
);

CREATE INDEX IF NOT EXISTS idx_notification_reads_employee ON notification_reads(employee_id);
CREATE INDEX IF NOT EXISTS idx_notification_reads_notification ON notification_reads(notification_id);
