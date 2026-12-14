-- V40: Add gender to employees and create production_schedule_assignments table for Dirty/Clean Area member rosters

ALTER TABLE employees
    ADD COLUMN gender VARCHAR(20);

ALTER TABLE employees
    ADD CONSTRAINT chk_employees_gender CHECK (gender IS NULL OR gender IN ('MALE', 'FEMALE'));

CREATE INDEX idx_employees_gender ON employees(gender);

CREATE TABLE production_schedule_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    schedule_id UUID NOT NULL REFERENCES production_schedules(id) ON DELETE CASCADE,
    area VARCHAR(30) NOT NULL CHECK (area IN ('DIRTY_AREA', 'CLEAN_AREA')),
    station VARCHAR(50) NOT NULL,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_prod_sched_assignment_employee UNIQUE (schedule_id, employee_id)
);

CREATE INDEX idx_prod_sched_assign_schedule ON production_schedule_assignments(schedule_id);
CREATE INDEX idx_prod_sched_assign_station ON production_schedule_assignments(schedule_id, station);
CREATE INDEX idx_prod_sched_assign_employee ON production_schedule_assignments(employee_id);
