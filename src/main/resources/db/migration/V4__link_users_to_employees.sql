ALTER TABLE users
    ALTER COLUMN employee_id TYPE UUID
    USING NULL;

ALTER TABLE users
    ADD CONSTRAINT users_employee_fk
    FOREIGN KEY (employee_id) REFERENCES employees(id);
