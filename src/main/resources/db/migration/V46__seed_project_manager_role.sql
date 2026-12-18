-- V46: Seed Project Manager role for Projects & Engineering module
INSERT INTO roles (role_name, description)
VALUES (
    'Project Manager',
    'Project Manager overseeing construction, electrical, mechanical, and facility projects, phases, material requests, and completion inspections'
)
ON CONFLICT (role_name) DO NOTHING;
