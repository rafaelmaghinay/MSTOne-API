ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS contact_number VARCHAR(30);

UPDATE employees
SET contact_number = contacts.contact_number
FROM (
    SELECT DISTINCT ON (employee_id) employee_id, contact_number
    FROM employee_contact_numbers
    WHERE is_primary = TRUE
    ORDER BY employee_id, updated_at DESC
) contacts
WHERE employees.id = contacts.employee_id;

DROP TABLE IF EXISTS employee_contact_numbers;
