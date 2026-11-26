-- ============================================================
-- V26: HOURLY PRODUCTION MONITORING (PHASE 3)
-- ============================================================

CREATE TABLE IF NOT EXISTS production_hourly_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    production_order_id UUID NOT NULL REFERENCES production_orders(id) ON DELETE CASCADE,
    time_slot_label VARCHAR(50),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    target_heads INTEGER NOT NULL DEFAULT 2000 CHECK (target_heads >= 0),
    actual_heads INTEGER NOT NULL DEFAULT 0 CHECK (actual_heads >= 0),
    variance_heads INTEGER NOT NULL DEFAULT 0,
    variance_percentage NUMERIC(6, 2),
    target_achievement_rate NUMERIC(6, 2),
    status VARCHAR(30) NOT NULL DEFAULT 'RECORDED' CHECK (status IN ('RECORDED', 'BREAK', 'STOPPED', 'PENDING')),
    remarks TEXT,
    recorded_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_hourly_log_time_order CHECK (start_time < end_time),
    CONSTRAINT uq_hourly_order_slot UNIQUE (production_order_id, start_time, end_time)
);

CREATE INDEX IF NOT EXISTS idx_hourly_logs_order ON production_hourly_logs(production_order_id);
CREATE INDEX IF NOT EXISTS idx_hourly_logs_start ON production_hourly_logs(start_time);
CREATE INDEX IF NOT EXISTS idx_hourly_logs_status ON production_hourly_logs(status);
