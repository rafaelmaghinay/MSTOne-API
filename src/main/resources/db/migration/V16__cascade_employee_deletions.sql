-- ============================================
-- V16: CASCADE EMPLOYEE DELETIONS
-- ============================================

-- 1. Cascade leave_requests on employee deletion
ALTER TABLE leave_requests
    DROP CONSTRAINT IF EXISTS leave_requests_employee_id_fkey;

ALTER TABLE leave_requests
    ADD CONSTRAINT leave_requests_employee_id_fkey
    FOREIGN KEY (employee_id)
    REFERENCES employees(id)
    ON DELETE CASCADE;

-- 2. Set null on reviewed_by when reviewer employee is deleted
ALTER TABLE leave_requests
    DROP CONSTRAINT IF EXISTS leave_requests_reviewed_by_fkey;

ALTER TABLE leave_requests
    ADD CONSTRAINT leave_requests_reviewed_by_fkey
    FOREIGN KEY (reviewed_by)
    REFERENCES employees(id)
    ON DELETE SET NULL;

-- 3. Set null on approver_id when approver employee is deleted
ALTER TABLE leave_approvals
    DROP CONSTRAINT IF EXISTS leave_approvals_approver_id_fkey;

ALTER TABLE leave_approvals
    ALTER COLUMN approver_id DROP NOT NULL;

ALTER TABLE leave_approvals
    ADD CONSTRAINT leave_approvals_approver_id_fkey
    FOREIGN KEY (approver_id)
    REFERENCES employees(id)
    ON DELETE SET NULL;
