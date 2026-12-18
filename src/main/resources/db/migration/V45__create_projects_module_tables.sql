-- =============================================================================
-- V45: Projects & Engineering Module
-- Tracks Construction, Electrical, Mechanical, Plumbing, HVAC, IT/Network,
-- Maintenance, and Facility Projects with Phases (simple-average progress),
-- Inspection-Gated Completion, Two-Step Material/Tool Requests + Direct
-- Warehouse Release Bypass, Leftover Material Returns, and Borrowed Assets.
-- =============================================================================

CREATE TABLE IF NOT EXISTS projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(40) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNING',
    location_area VARCHAR(150),
    project_lead_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    department_id UUID REFERENCES departments(id) ON DELETE SET NULL,
    estimated_budget NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    overall_progress_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    start_date DATE,
    target_end_date DATE,
    actual_end_date DATE,
    inspected_by_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    inspected_at TIMESTAMPTZ,
    inspection_remarks TEXT,
    created_by_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_projects_status ON projects (status);
CREATE INDEX IF NOT EXISTS idx_projects_category ON projects (category);
CREATE INDEX IF NOT EXISTS idx_projects_created_at ON projects (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_projects_lead ON projects (project_lead_employee_id);

CREATE TABLE IF NOT EXISTS project_phases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    phase_order INTEGER NOT NULL DEFAULT 1,
    phase_name VARCHAR(150) NOT NULL,
    description TEXT,
    progress_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00
        CHECK (progress_percent >= 0 AND progress_percent <= 100),
    status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    start_date DATE,
    target_end_date DATE,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_project_phases_project_order ON project_phases (project_id, phase_order);

CREATE TABLE IF NOT EXISTS project_material_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_number VARCHAR(50) NOT NULL UNIQUE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    phase_id UUID REFERENCES project_phases(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    direct_release BOOLEAN NOT NULL DEFAULT FALSE,
    requested_by_employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    released_by_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    released_at TIMESTAMPTZ,
    rejection_reason TEXT,
    purpose TEXT,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_pmr_project_status ON project_material_requests (project_id, status);
CREATE INDEX IF NOT EXISTS idx_pmr_status_requested_at ON project_material_requests (status, requested_at DESC);

CREATE TABLE IF NOT EXISTS project_material_request_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL REFERENCES project_material_requests(id) ON DELETE CASCADE,
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    asset_id UUID REFERENCES item_assets(id) ON DELETE SET NULL,
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE RESTRICT,
    return_location_id UUID REFERENCES storage_locations(id) ON DELETE SET NULL,
    requested_quantity NUMERIC(12, 2) NOT NULL,
    released_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    returned_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    unit_cost_snapshot NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    return_condition VARCHAR(30),
    asset_returned_at TIMESTAMPTZ,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_pmri_request ON project_material_request_items (request_id);
CREATE INDEX IF NOT EXISTS idx_pmri_item ON project_material_request_items (item_id);
CREATE INDEX IF NOT EXISTS idx_pmri_asset ON project_material_request_items (asset_id);

CREATE TABLE IF NOT EXISTS project_progress_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    phase_id UUID REFERENCES project_phases(id) ON DELETE SET NULL,
    event_type VARCHAR(40) NOT NULL,
    previous_percent NUMERIC(5, 2),
    new_percent NUMERIC(5, 2),
    remarks TEXT,
    logged_by_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    logged_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_project_logs_project_time ON project_progress_logs (project_id, logged_at DESC);
