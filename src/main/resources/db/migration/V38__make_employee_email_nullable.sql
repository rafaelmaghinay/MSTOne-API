-- ============================================
-- V38: MAKE EMPLOYEES.EMAIL NULLABLE (OPTIONAL)
-- ============================================

ALTER TABLE employees
    ALTER COLUMN email DROP NOT NULL;

UPDATE employees
SET email = NULL
WHERE BTRIM(email) = '';
