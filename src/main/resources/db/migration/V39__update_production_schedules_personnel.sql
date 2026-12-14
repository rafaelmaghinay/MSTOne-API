-- ============================================================
-- V39: UPDATE PRODUCTION_SCHEDULES PERSONNEL ASSIGNMENTS
-- Rename line_leader_id -> receiving_leader_id
-- Add dirty_qa_id and clean_qa_id
-- ============================================================

ALTER TABLE production_schedules
    RENAME COLUMN line_leader_id TO receiving_leader_id;

DROP INDEX IF EXISTS idx_prod_sched_line_leader;
CREATE INDEX IF NOT EXISTS idx_prod_sched_receiving_leader
    ON production_schedules(receiving_leader_id);

ALTER TABLE production_schedules
    ADD COLUMN IF NOT EXISTS dirty_qa_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS clean_qa_id UUID REFERENCES employees(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_prod_sched_dirty_qa
    ON production_schedules(dirty_qa_id);
CREATE INDEX IF NOT EXISTS idx_prod_sched_clean_qa
    ON production_schedules(clean_qa_id);
