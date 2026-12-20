-- Reference data required by the application in every environment.
INSERT INTO roles (name, description, created_at, version) VALUES
 ('ROLE_ADMIN',      'System administrator with full access', CURRENT_TIMESTAMP, 0),
 ('ROLE_PRINCIPAL',  'Principal: academic and administrative oversight', CURRENT_TIMESTAMP, 0),
 ('ROLE_TEACHER',    'Teacher: attendance, marks and timetable', CURRENT_TIMESTAMP, 0),
 ('ROLE_STUDENT',    'Student portal access', CURRENT_TIMESTAMP, 0),
 ('ROLE_PARENT',     'Parent portal access', CURRENT_TIMESTAMP, 0),
 ('ROLE_ACCOUNTANT', 'Accountant: fees and salary', CURRENT_TIMESTAMP, 0),
 ('ROLE_LIBRARIAN',  'Librarian: library management', CURRENT_TIMESTAMP, 0);

INSERT INTO schools (name, code, board, city, state, created_at, version)
VALUES ('SmartSchool Public School', 'SSPS', 'CBSE', 'New Delhi', 'Delhi', CURRENT_TIMESTAMP, 0);

INSERT INTO academic_years (name, start_date, end_date, is_current, created_at, version)
VALUES ('2026-27', '2026-04-01', '2027-03-31', TRUE, CURRENT_TIMESTAMP, 0);

INSERT INTO classes (name, numeric_level, description, created_at, version) VALUES
 ('Nursery', 0, 'Pre-primary', CURRENT_TIMESTAMP, 0),
 ('Class 1', 1, 'Primary', CURRENT_TIMESTAMP, 0),
 ('Class 2', 2, 'Primary', CURRENT_TIMESTAMP, 0),
 ('Class 3', 3, 'Primary', CURRENT_TIMESTAMP, 0),
 ('Class 4', 4, 'Primary', CURRENT_TIMESTAMP, 0),
 ('Class 5', 5, 'Primary', CURRENT_TIMESTAMP, 0),
 ('Class 6', 6, 'Middle', CURRENT_TIMESTAMP, 0),
 ('Class 7', 7, 'Middle', CURRENT_TIMESTAMP, 0),
 ('Class 8', 8, 'Middle', CURRENT_TIMESTAMP, 0),
 ('Class 9', 9, 'Secondary', CURRENT_TIMESTAMP, 0),
 ('Class 10', 10, 'Secondary', CURRENT_TIMESTAMP, 0),
 ('Class 11', 11, 'Senior secondary', CURRENT_TIMESTAMP, 0),
 ('Class 12', 12, 'Senior secondary', CURRENT_TIMESTAMP, 0);
