ALTER TABLE employees
    DROP CONSTRAINT IF EXISTS employees_department_id_fkey;

ALTER TABLE employees
    ADD CONSTRAINT employees_department_id_fkey
    FOREIGN KEY (department_id)
    REFERENCES departments(id)
    ON DELETE SET NULL;
