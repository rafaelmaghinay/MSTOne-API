-- ============================================
-- V14: SEED STANDARD ROLES
-- ============================================

INSERT INTO roles (role_name, description)
VALUES 
    ('Software Engineer', 'Full developer and system administrator access across all endpoints and configuration'),
    ('Employee', 'Standard employee role with self-service leave entitlement, balance viewing, and leave application rights'),
    ('ADMIN', 'System Administrator'),
    ('HR_ADMIN', 'Human Resources Manager with employee and leave management permissions')
ON CONFLICT (role_name) DO NOTHING;
