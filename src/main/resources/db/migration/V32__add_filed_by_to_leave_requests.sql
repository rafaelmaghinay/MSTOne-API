-- ============================================
-- V32: ADD FILED_BY COLUMN TO LEAVE_REQUESTS
-- Tracks which employee (e.g. Production Supervisor / Supervisor) filed
-- a leave application on behalf of another employee.
-- ============================================

ALTER TABLE leave_requests
    ADD COLUMN IF NOT EXISTS filed_by UUID REFERENCES employees(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS leave_requests_filed_by_idx
    ON leave_requests (filed_by);
