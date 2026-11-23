-- ============================================================
-- V17: INVENTORY & ASSET MANAGEMENT FOUNDATION (PHASE 1)
-- ============================================================

-- 1. Ensure Inventory Management Roles Exist
INSERT INTO roles (role_name, description)
VALUES 
    ('CEO', 'Chief Executive Officer with full oversight and executive approval'),
    ('COO', 'Chief Operating Officer with full operational monitoring and oversight'),
    ('Supervisor', 'Department supervisor with inventory request and asset accountability rights'),
    ('Purchasing', 'Purchasing officer with stock level visibility and receiving oversight'),
    ('Inventory', 'Warehouse and inventory manager with full stock, receiving, issuance, and asset control'),
    ('Finance', 'Finance officer with inventory valuation and audit access')
ON CONFLICT (role_name) DO NOTHING;

-- 2. Item Categories
CREATE TABLE IF NOT EXISTS item_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_code VARCHAR(50) NOT NULL UNIQUE,
    category_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_item_categories_active ON item_categories (is_active);

-- 3. Units of Measure
CREATE TABLE IF NOT EXISTS units_of_measure (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unit_code VARCHAR(30) NOT NULL UNIQUE,
    unit_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_units_of_measure_active ON units_of_measure (is_active);

-- 4. Warehouses
CREATE TABLE IF NOT EXISTS warehouses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    warehouse_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_warehouses_active ON warehouses (is_active);

-- 5. Storage Locations
CREATE TABLE IF NOT EXISTS storage_locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_code VARCHAR(50) NOT NULL UNIQUE,
    location_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_storage_locations_wh ON storage_locations (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_storage_locations_active ON storage_locations (is_active);

-- 6. Items Masterlist
CREATE TABLE IF NOT EXISTS items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_code VARCHAR(50) NOT NULL UNIQUE,
    item_name VARCHAR(150) NOT NULL,
    description TEXT,
    category_id UUID NOT NULL REFERENCES item_categories(id) ON DELETE RESTRICT,
    unit_id UUID NOT NULL REFERENCES units_of_measure(id) ON DELETE RESTRICT,
    tracking_type VARCHAR(30) NOT NULL DEFAULT 'QUANTITY' CHECK (tracking_type IN ('QUANTITY', 'INDIVIDUAL')),
    minimum_stock NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    reorder_quantity NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    unit_cost NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_items_category ON items (category_id);
CREATE INDEX IF NOT EXISTS idx_items_unit ON items (unit_id);
CREATE INDEX IF NOT EXISTS idx_items_tracking_type ON items (tracking_type);
CREATE INDEX IF NOT EXISTS idx_items_active ON items (is_active);

-- 7. Item Assets (Individual Equipment & Asset Accountability)
CREATE TABLE IF NOT EXISTS item_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    asset_tag VARCHAR(50) NOT NULL UNIQUE,
    serial_number VARCHAR(100),
    brand VARCHAR(100),
    model VARCHAR(100),
    acquisition_date DATE,
    acquisition_cost NUMERIC(12, 2),
    condition VARCHAR(50) NOT NULL DEFAULT 'GOOD',
    asset_status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    current_location_id UUID REFERENCES storage_locations(id) ON DELETE SET NULL,
    assigned_to_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_item_assets_item ON item_assets (item_id);
CREATE INDEX IF NOT EXISTS idx_item_assets_status ON item_assets (asset_status);
CREATE INDEX IF NOT EXISTS idx_item_assets_location ON item_assets (current_location_id);
CREATE INDEX IF NOT EXISTS idx_item_assets_assigned ON item_assets (assigned_to_employee_id);

-- 8. Inventory Balances (Current Stock by Item & Location)
CREATE TABLE IF NOT EXISTS inventory_balances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    location_id UUID NOT NULL REFERENCES storage_locations(id) ON DELETE CASCADE,
    quantity_on_hand NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (quantity_on_hand >= 0),
    quantity_reserved NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (quantity_reserved >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT inventory_balances_item_location_unique UNIQUE (item_id, location_id)
);

CREATE INDEX IF NOT EXISTS idx_inventory_balances_item ON inventory_balances (item_id);
CREATE INDEX IF NOT EXISTS idx_inventory_balances_location ON inventory_balances (location_id);

-- 9. Inventory Movements (Audit Ledger)
CREATE TABLE IF NOT EXISTS inventory_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    from_location_id UUID REFERENCES storage_locations(id) ON DELETE SET NULL,
    to_location_id UUID REFERENCES storage_locations(id) ON DELETE SET NULL,
    movement_type VARCHAR(30) NOT NULL,
    reference_id UUID,
    reference_number VARCHAR(100),
    quantity NUMERIC(12, 2) NOT NULL,
    unit_cost NUMERIC(12, 2),
    performed_by UUID REFERENCES employees(id) ON DELETE SET NULL,
    movement_date TIMESTAMPTZ NOT NULL DEFAULT now(),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_inventory_movements_item ON inventory_movements (item_id);
CREATE INDEX IF NOT EXISTS idx_inventory_movements_date ON inventory_movements (movement_date);
CREATE INDEX IF NOT EXISTS idx_inventory_movements_type ON inventory_movements (movement_type);

-- 10. Seed Initial Categories
INSERT INTO item_categories (category_code, category_name, description)
VALUES
    ('CONSUMABLES', 'Consumables', 'Gloves, detergents, chlorine, sanitizing chemicals'),
    ('SPARE_PARTS', 'Spare Parts', 'Bearings, motors, belts, electrical components'),
    ('OFFICE_SUPPLIES', 'Office Supplies', 'Bond paper, pens, printer ink, folders'),
    ('TOOLS_EQUIPMENT', 'Tools & Equipment', 'Drills, weighing scales, knives, hand tools'),
    ('COMPANY_ASSETS', 'Company Assets', 'Computers, printers, furniture, vehicles'),
    ('PRODUCTION_SUPPLIES', 'Production Supplies', 'Packaging, food-grade chemicals, lubricants')
ON CONFLICT (category_code) DO NOTHING;

-- 11. Seed Initial Units of Measure
INSERT INTO units_of_measure (unit_code, unit_name, description)
VALUES
    ('PCS', 'Pieces', 'Individual units / items'),
    ('BOX', 'Box', 'Box container packaging'),
    ('KG', 'Kilogram', 'Kilogram weight measurement'),
    ('LTR', 'Liter', 'Liter volume measurement'),
    ('GAL', 'Gallon', 'Gallon liquid measurement'),
    ('PAIR', 'Pair', 'Set of two corresponding items'),
    ('ROLL', 'Roll', 'Roll of material or tape'),
    ('SET', 'Set', 'Assembled group of items'),
    ('PACK', 'Pack', 'Bundled packet of items')
ON CONFLICT (unit_code) DO NOTHING;

-- 12. Seed Default MS Tinio Warehouses & Locations
INSERT INTO warehouses (warehouse_code, warehouse_name, description)
VALUES
    ('WH-MAIN', 'Main Warehouse', 'General inventory storage for materials, parts, and equipment'),
    ('WH-PROD', 'Production Area', 'Active plant floor areas with deployed equipment and materials'),
    ('WH-ADMIN', 'Administration', 'Office areas holding administrative supplies and office assets')
ON CONFLICT (warehouse_code) DO NOTHING;

-- Seed locations under WH-MAIN
INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-RM-A', 'Storage Room A', 'Dry goods and consumables storage'
FROM warehouses w WHERE w.warehouse_code = 'WH-MAIN'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-RM-B', 'Storage Room B', 'Spare parts and maintenance supplies'
FROM warehouses w WHERE w.warehouse_code = 'WH-MAIN'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-EQ-STORAGE', 'Equipment Storage', 'Secured tools and movable equipment storage'
FROM warehouses w WHERE w.warehouse_code = 'WH-MAIN'
ON CONFLICT (location_code) DO NOTHING;

-- Seed locations under WH-PROD
INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-SLAUGHTER', 'Slaughtering Area', 'Primary poultry processing station'
FROM warehouses w WHERE w.warehouse_code = 'WH-PROD'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-EVISCERATION', 'Evisceration Area', 'Processing and evisceration floor'
FROM warehouses w WHERE w.warehouse_code = 'WH-PROD'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-PACKAGING', 'Packaging Area', 'Packaging line and final boxing'
FROM warehouses w WHERE w.warehouse_code = 'WH-PROD'
ON CONFLICT (location_code) DO NOTHING;

-- Seed locations under WH-ADMIN
INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-ACCOUNTING', 'Accounting Office', 'Accounting workstation area'
FROM warehouses w WHERE w.warehouse_code = 'WH-ADMIN'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-PURCHASING', 'Purchasing Office', 'Procurement and supplier coordination office'
FROM warehouses w WHERE w.warehouse_code = 'WH-ADMIN'
ON CONFLICT (location_code) DO NOTHING;

INSERT INTO storage_locations (warehouse_id, location_code, location_name, description)
SELECT w.id, 'LOC-MANAGEMENT', 'Management Office', 'Executive and supervisory management office'
FROM warehouses w WHERE w.warehouse_code = 'WH-ADMIN'
ON CONFLICT (location_code) DO NOTHING;
