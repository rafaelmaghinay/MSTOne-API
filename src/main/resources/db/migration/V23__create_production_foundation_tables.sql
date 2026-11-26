-- ============================================================
-- V23: PRODUCTION FOUNDATION (PHASE 1)
-- ============================================================

-- 1. Ensure production roles exist
INSERT INTO roles (role_name, description)
VALUES 
    ('Line Leader', 'Line Leader recording receiving, hourly production, downtime, and daily output'),
    ('Production Supervisor', 'Production Supervisor creating schedules, assigning personnel, monitoring and validating orders'),
    ('QA Personnel', 'QA Personnel recording defects, FCB/FCC classifications, and product disposition')
ON CONFLICT (role_name) DO NOTHING;

-- 2. Create production_schedules table
CREATE TABLE IF NOT EXISTS production_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    schedule_number VARCHAR(50) NOT NULL UNIQUE,
    production_date DATE NOT NULL,
    target_heads INTEGER NOT NULL CHECK (target_heads > 0),
    planned_start TIME,
    planned_end TIME,
    production_line VARCHAR(50) NOT NULL DEFAULT 'Line 1',
    line_leader_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    supervisor_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('DRAFT', 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    remarks TEXT,
    created_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_prod_sched_number ON production_schedules(schedule_number);
CREATE INDEX IF NOT EXISTS idx_prod_sched_date ON production_schedules(production_date);
CREATE INDEX IF NOT EXISTS idx_prod_sched_status ON production_schedules(status);
CREATE INDEX IF NOT EXISTS idx_prod_sched_supervisor ON production_schedules(supervisor_id);
CREATE INDEX IF NOT EXISTS idx_prod_sched_line_leader ON production_schedules(line_leader_id);

-- 3. Create production_orders table
CREATE TABLE IF NOT EXISTS production_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number VARCHAR(50) NOT NULL UNIQUE,
    schedule_id UUID REFERENCES production_schedules(id) ON DELETE SET NULL,
    production_date DATE NOT NULL,
    production_line VARCHAR(50) NOT NULL DEFAULT 'Line 1',
    target_heads INTEGER NOT NULL CHECK (target_heads > 0),
    actual_heads_processed INTEGER NOT NULL DEFAULT 0 CHECK (actual_heads_processed >= 0),
    line_leader_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    supervisor_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'PENDING_VALIDATION', 'RETURNED', 'VALIDATED', 'CLOSED')),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    submitted_at TIMESTAMPTZ,
    submitted_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    validated_at TIMESTAMPTZ,
    validated_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    closed_at TIMESTAMPTZ,
    closed_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_prod_orders_number ON production_orders(order_number);
CREATE INDEX IF NOT EXISTS idx_prod_orders_date ON production_orders(production_date);
CREATE INDEX IF NOT EXISTS idx_prod_orders_status ON production_orders(status);
CREATE INDEX IF NOT EXISTS idx_prod_orders_schedule ON production_orders(schedule_id);
CREATE INDEX IF NOT EXISTS idx_prod_orders_line_leader ON production_orders(line_leader_id);
CREATE INDEX IF NOT EXISTS idx_prod_orders_supervisor ON production_orders(supervisor_id);

-- 4. Create production_order_reviews table
CREATE TABLE IF NOT EXISTS production_order_reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE CASCADE,
    reviewer_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    action VARCHAR(30) NOT NULL CHECK (action IN ('SUBMITTED', 'RETURNED', 'VALIDATED', 'CLOSED', 'REOPENED')),
    comments TEXT,
    reviewed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_prod_reviews_order ON production_order_reviews(production_order_id);
CREATE INDEX IF NOT EXISTS idx_prod_reviews_reviewer ON production_order_reviews(reviewer_id);

-- 5. Create production_audit_logs table
CREATE TABLE IF NOT EXISTS production_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    production_order_id UUID REFERENCES production_orders(id) ON DELETE CASCADE,
    entity_name VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(30) NOT NULL,
    performed_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    details TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_prod_audit_order ON production_audit_logs(production_order_id);
CREATE INDEX IF NOT EXISTS idx_prod_audit_entity ON production_audit_logs(entity_name, entity_id);
CREATE INDEX IF NOT EXISTS idx_prod_audit_time ON production_audit_logs(timestamp);
