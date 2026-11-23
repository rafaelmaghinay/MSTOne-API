-- ============================================
-- V22: ENSURE SYSTEM ADMIN ROLE EXISTS
-- ============================================

INSERT INTO roles (role_name, description)
SELECT 'System Admin', 'Full system administrator access across all endpoints and configuration'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE LOWER(role_name) = 'system admin'
);
