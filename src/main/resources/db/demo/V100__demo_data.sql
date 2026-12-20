-- =====================================================================
-- Illustrative sample data for evaluation (SPRING_PROFILES_ACTIVE=demo).
-- Uses natural-key subqueries instead of hard-coded ids (MySQL and H2 compatible).
-- No user accounts here: demo logins are created at startup with APP_DEMO_PASSWORD.
-- =====================================================================

UPDATE schools SET address = '12 Vidya Marg, Sector 5', pincode = '110075', phone = '011-45678900',
    email = 'office@smartschool.example', website = 'https://smartschool.example', principal_name = 'Dr. Meera Iyer',
    affiliation_no = '2730123' WHERE code = 'SSPS';

-- ---------- Employees & teachers ----------
INSERT INTO employees (employee_code, first_name, last_name, gender, date_of_birth, phone, email, address, designation, department, employee_type, joining_date, status, created_at, version) VALUES
 ('EMP-0001', 'Anita', 'Verma', 'FEMALE', '1985-03-12', '9810000001', 'anita.verma@smartschool.example', 'Dwarka, New Delhi', 'PGT Mathematics', 'Mathematics', 'TEACHING', '2015-06-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0002', 'Rajesh', 'Kumar', 'MALE', '1982-07-21', '9810000002', 'rajesh.kumar@smartschool.example', 'Janakpuri, New Delhi', 'TGT Science', 'Science', 'TEACHING', '2016-04-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0003', 'Sunita', 'Sharma', 'FEMALE', '1988-11-02', '9810000003', 'sunita.sharma@smartschool.example', 'Uttam Nagar, New Delhi', 'TGT English', 'Languages', 'TEACHING', '2018-07-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0004', 'Mohammed', 'Arif', 'MALE', '1986-01-15', '9810000004', 'm.arif@smartschool.example', 'Palam, New Delhi', 'TGT Social Science', 'Social Science', 'TEACHING', '2017-04-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0005', 'Priya', 'Nair', 'FEMALE', '1990-05-30', '9810000005', 'priya.nair@smartschool.example', 'Dwarka, New Delhi', 'TGT Hindi', 'Languages', 'TEACHING', '2019-06-15', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0006', 'Vikram', 'Singh', 'MALE', '1984-09-09', '9810000006', 'vikram.singh@smartschool.example', 'Najafgarh, New Delhi', 'PGT Computer Science', 'Computer Science', 'TEACHING', '2014-04-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0007', 'Suresh', 'Gupta', 'MALE', '1980-02-18', '9810000007', 'suresh.gupta@smartschool.example', 'Dwarka, New Delhi', 'Accountant', 'Accounts', 'NON_TEACHING', '2013-04-01', 'ACTIVE', CURRENT_TIMESTAMP, 0),
 ('EMP-0008', 'Kavita', 'Nair', 'FEMALE', '1987-12-05', '9810000008', 'kavita.nair@smartschool.example', 'Dwarka, New Delhi', 'Librarian', 'Library', 'NON_TEACHING', '2018-04-01', 'ACTIVE', CURRENT_TIMESTAMP, 0);

INSERT INTO teachers (employee_id, qualification, specialization, experience_years, created_at, version)
SELECT id, 'M.Sc., B.Ed.', designation, 8, CURRENT_TIMESTAMP, 0 FROM employees WHERE employee_type = 'TEACHING';

-- ---------- Sections ----------
INSERT INTO sections (name, class_id, class_teacher_id, capacity, room_no, created_at, version)
SELECT 'A', c.id, t.id, 40, '106', CURRENT_TIMESTAMP, 0 FROM classes c, teachers t JOIN employees e ON e.id = t.employee_id
WHERE c.name = 'Class 6' AND e.employee_code = 'EMP-0003';
INSERT INTO sections (name, class_id, class_teacher_id, capacity, room_no, created_at, version)
SELECT 'A', c.id, t.id, 40, '201', CURRENT_TIMESTAMP, 0 FROM classes c, teachers t JOIN employees e ON e.id = t.employee_id
WHERE c.name = 'Class 8' AND e.employee_code = 'EMP-0001';
INSERT INTO sections (name, class_id, class_teacher_id, capacity, room_no, created_at, version)
SELECT 'B', c.id, t.id, 40, '202', CURRENT_TIMESTAMP, 0 FROM classes c, teachers t JOIN employees e ON e.id = t.employee_id
WHERE c.name = 'Class 8' AND e.employee_code = 'EMP-0002';
INSERT INTO sections (name, class_id, class_teacher_id, capacity, room_no, created_at, version)
SELECT 'A', c.id, t.id, 40, '301', CURRENT_TIMESTAMP, 0 FROM classes c, teachers t JOIN employees e ON e.id = t.employee_id
WHERE c.name = 'Class 10' AND e.employee_code = 'EMP-0006';

-- ---------- Subjects ----------
INSERT INTO subjects (name, code, class_id, max_marks, pass_marks, created_at, version)
SELECT s.name, s.code, c.id, 100, 33, CURRENT_TIMESTAMP, 0 FROM classes c,
 (SELECT 'English' AS name, 'ENG' AS code UNION ALL SELECT 'Hindi', 'HIN' UNION ALL SELECT 'Mathematics', 'MAT'
  UNION ALL SELECT 'Science', 'SCI' UNION ALL SELECT 'Social Science', 'SST') s
WHERE c.name IN ('Class 6', 'Class 8', 'Class 10');
INSERT INTO subjects (name, code, class_id, max_marks, pass_marks, created_at, version)
SELECT 'Computer Applications', 'CA', id, 100, 33, CURRENT_TIMESTAMP, 0 FROM classes WHERE name = 'Class 10';

-- ---------- Parents ----------
INSERT INTO parents (father_name, mother_name, primary_phone, email, occupation, address, created_at, version) VALUES
 ('Ramesh Kumar', 'Sita Devi', '9876500001', 'ramesh.k@example.com', 'Engineer', 'Dwarka Sec 7, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Anil Sharma', 'Pooja Sharma', '9876500002', 'anil.s@example.com', 'Business', 'Janakpuri, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Harpreet Singh', 'Gurpreet Kaur', '9876500003', NULL, 'Government service', 'Uttam Nagar, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Suresh Patel', 'Meena Patel', '9876500004', 'suresh.p@example.com', 'Doctor', 'Palam, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Manoj Yadav', 'Rekha Yadav', '9876500005', NULL, 'Farmer', 'Najafgarh, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Imran Khan', 'Shabana Khan', '9876500006', 'imran.k@example.com', 'Teacher', 'Dwarka Sec 12, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Venkat Rao', 'Lakshmi Rao', '9876500007', NULL, 'Banker', 'Dwarka Sec 3, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Deepak Joshi', 'Kiran Joshi', '9876500008', 'deepak.j@example.com', 'Lawyer', 'Vikaspuri, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Sanjay Mehta', 'Neha Mehta', '9876500009', NULL, 'Chartered Accountant', 'Janakpuri, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Arun Das', 'Mitali Das', '9876500010', NULL, 'Architect', 'Dwarka Sec 22, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Rakesh Chauhan', 'Sunita Chauhan', '9876500011', NULL, 'Police', 'Palam, New Delhi', CURRENT_TIMESTAMP, 0),
 ('Gopal Iyer', 'Radha Iyer', '9876500012', 'gopal.i@example.com', 'Scientist', 'Dwarka Sec 6, New Delhi', CURRENT_TIMESTAMP, 0);

-- ---------- Students ----------
INSERT INTO students (admission_no, first_name, last_name, date_of_birth, gender, blood_group, address, city, state, pincode, admission_date, section_id, roll_number, parent_id, status, created_at, version)
SELECT d.adm, d.fn, d.ln, d.dob, d.g, d.bg, p.address, 'New Delhi', 'Delhi', '110075', d.admdate, sec.id, d.roll, p.id, 'ACTIVE', CURRENT_TIMESTAMP, 0
FROM (
  SELECT 'ADM202600001' AS adm, 'Rahul' AS fn, 'Kumar' AS ln, DATE '2013-05-14' AS dob, 'MALE' AS g, 'B+' AS bg, DATE '2026-04-02' AS admdate, 'Class 8' AS cls, 'A' AS sec, 1 AS roll, '9876500001' AS phone
  UNION ALL SELECT 'ADM202600002', 'Priya', 'Sharma', DATE '2015-08-22', 'FEMALE', 'O+', DATE '2026-04-02', 'Class 6', 'A', 1, '9876500002'
  UNION ALL SELECT 'ADM202600003', 'Amit', 'Singh', DATE '2011-01-30', 'MALE', 'A+', DATE '2026-04-03', 'Class 10', 'A', 1, '9876500003'
  UNION ALL SELECT 'ADM202600004', 'Sneha', 'Patel', DATE '2013-11-05', 'FEMALE', 'AB+', DATE '2026-04-03', 'Class 8', 'A', 2, '9876500004'
  UNION ALL SELECT 'ADM202600005', 'Rohit', 'Yadav', DATE '2013-03-19', 'MALE', 'B-', DATE '2026-04-04', 'Class 8', 'A', 3, '9876500005'
  UNION ALL SELECT 'ADM202600006', 'Ayesha', 'Khan', DATE '2013-07-07', 'FEMALE', 'O-', DATE '2026-04-04', 'Class 8', 'B', 1, '9876500006'
  UNION ALL SELECT 'ADM202600007', 'Karthik', 'Rao', DATE '2011-09-12', 'MALE', 'A-', DATE '2026-04-05', 'Class 10', 'A', 2, '9876500007'
  UNION ALL SELECT 'ADM202600008', 'Ishita', 'Joshi', DATE '2015-02-25', 'FEMALE', 'B+', DATE '2026-04-05', 'Class 6', 'A', 2, '9876500008'
  UNION ALL SELECT 'ADM202600009', 'Arjun', 'Mehta', DATE '2013-12-01', 'MALE', 'O+', DATE '2026-04-06', 'Class 8', 'B', 2, '9876500009'
  UNION ALL SELECT 'ADM202600010', 'Ananya', 'Das', DATE '2011-04-17', 'FEMALE', 'A+', DATE '2026-04-06', 'Class 10', 'A', 3, '9876500010'
  UNION ALL SELECT 'ADM202600011', 'Vivek', 'Chauhan', DATE '2013-06-28', 'MALE', 'B+', DATE '2026-04-07', 'Class 8', 'A', 4, '9876500011'
  UNION ALL SELECT 'ADM202600012', 'Meera', 'Iyer', DATE '2015-10-10', 'FEMALE', 'AB-', DATE '2026-04-07', 'Class 6', 'A', 3, '9876500012'
  UNION ALL SELECT 'ADM202600013', 'Neha', 'Kumar', DATE '2015-01-09', 'FEMALE', 'B+', DATE '2026-04-08', 'Class 6', 'A', 4, '9876500001'
  UNION ALL SELECT 'ADM202600014', 'Kabir', 'Sharma', DATE '2011-02-14', 'MALE', 'O+', DATE '2026-04-08', 'Class 10', 'A', 4, '9876500002'
  UNION ALL SELECT 'ADM202600015', 'Simran', 'Kaur', DATE '2013-08-30', 'FEMALE', 'A+', DATE '2026-04-09', 'Class 8', 'B', 3, '9876500003'
  UNION ALL SELECT 'ADM202600016', 'Aarav', 'Patel', DATE '2015-12-20', 'MALE', 'B+', DATE '2026-04-09', 'Class 6', 'A', 5, '9876500004'
) d
JOIN classes c ON c.name = d.cls
JOIN sections sec ON sec.class_id = c.id AND sec.name = d.sec
JOIN parents p ON p.primary_phone = d.phone;

INSERT INTO admissions (application_no, student_id, academic_year_id, class_id, admission_date, status, created_at, version)
SELECT CONCAT('APP2026', SUBSTRING(s.admission_no, 8, 5)), s.id, y.id, sec.class_id, s.admission_date, 'APPROVED', CURRENT_TIMESTAMP, 0
FROM students s JOIN sections sec ON sec.id = s.section_id, academic_years y WHERE y.name = '2026-27';

-- ---------- Fee structure ----------
INSERT INTO fee_structure (class_id, academic_year_id, fee_type, amount, due_date, description, created_at, version)
SELECT c.id, y.id, f.fee_type, CASE c.name WHEN 'Class 6' THEN f.base WHEN 'Class 8' THEN f.base * 1.25 ELSE f.base * 1.5 END,
       f.due, f.descr, CURRENT_TIMESTAMP, 0
FROM classes c, academic_years y,
 (SELECT 'TUITION' AS fee_type, 24000 AS base, DATE '2026-04-30' AS due, 'Annual tuition fee' AS descr
  UNION ALL SELECT 'EXAMINATION', 2000, DATE '2026-09-01', 'Half-yearly and annual examinations'
  UNION ALL SELECT 'ANNUAL', 5000, DATE '2026-06-30', 'Annual charges (activities, sports, lab)') f
WHERE c.name IN ('Class 6', 'Class 8', 'Class 10') AND y.name = '2026-27';

-- ---------- Fee payments and receipts ----------
INSERT INTO fee_payments (student_id, fee_structure_id, amount, payment_date, payment_mode, payment_reference, transaction_ref, status, created_at, version)
SELECT s.id, fs.id, d.amount, d.pdate, d.mode, d.ref, d.txn, 'SUCCESS', CURRENT_TIMESTAMP, 0
FROM (
  SELECT 'ADM202600001' AS adm, 'TUITION' AS ft, 30000 AS amount, DATE '2026-04-20' AS pdate, 'UPI' AS mode, 'demo-pay-0001' AS ref, 'UPI6045123401' AS txn
  UNION ALL SELECT 'ADM202600002', 'TUITION', 12000, DATE '2026-05-10', 'CASH', 'demo-pay-0002', NULL
  UNION ALL SELECT 'ADM202600003', 'TUITION', 36000, DATE '2026-06-05', 'NET_BANKING', 'demo-pay-0003', 'NB88213344'
  UNION ALL SELECT 'ADM202600004', 'TUITION', 30000, DATE '2026-07-12', 'CHEQUE', 'demo-pay-0004', 'CHQ004512'
  UNION ALL SELECT 'ADM202600007', 'ANNUAL', 7500, DATE '2026-08-18', 'UPI', 'demo-pay-0005', 'UPI6045123402'
  UNION ALL SELECT 'ADM202600001', 'ANNUAL', 6250, DATE '2026-09-22', 'CARD', 'demo-pay-0006', 'CARD771100'
  UNION ALL SELECT 'ADM202600010', 'TUITION', 18000, DATE '2026-10-15', 'CASH', 'demo-pay-0007', NULL
  UNION ALL SELECT 'ADM202600006', 'TUITION', 30000, DATE '2026-11-08', 'UPI', 'demo-pay-0008', 'UPI6045123403'
  UNION ALL SELECT 'ADM202600009', 'EXAMINATION', 2500, DATE '2026-12-02', 'CASH', 'demo-pay-0009', NULL
) d
JOIN students s ON s.admission_no = d.adm
JOIN sections sec ON sec.id = s.section_id
JOIN fee_structure fs ON fs.class_id = sec.class_id AND fs.fee_type = d.ft;

INSERT INTO fee_receipts (receipt_no, payment_id, issued_at, created_at, version)
SELECT CONCAT('RCP-DEMO-', LPAD(CAST(p.id AS CHAR), 6, '0')), p.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
FROM fee_payments p WHERE p.payment_reference LIKE 'demo-pay-%';

-- ---------- Attendance (last few days, relative to the load date) ----------
INSERT INTO student_attendance (student_id, attendance_date, status, created_at, version)
SELECT s.id, CURRENT_DATE - INTERVAL '1' DAY, CASE WHEN MOD(s.id, 6) = 0 THEN 'ABSENT' ELSE 'PRESENT' END, CURRENT_TIMESTAMP, 0 FROM students s;
INSERT INTO student_attendance (student_id, attendance_date, status, created_at, version)
SELECT s.id, CURRENT_DATE - INTERVAL '2' DAY, CASE WHEN MOD(s.id, 5) = 0 THEN 'ABSENT' WHEN MOD(s.id, 7) = 0 THEN 'LATE' ELSE 'PRESENT' END, CURRENT_TIMESTAMP, 0 FROM students s;
INSERT INTO student_attendance (student_id, attendance_date, status, created_at, version)
SELECT s.id, CURRENT_DATE - INTERVAL '3' DAY, CASE WHEN MOD(s.id, 8) = 0 THEN 'LEAVE' ELSE 'PRESENT' END, CURRENT_TIMESTAMP, 0 FROM students s;
INSERT INTO student_attendance (student_id, attendance_date, status, created_at, version)
SELECT s.id, CURRENT_DATE - INTERVAL '4' DAY, CASE WHEN MOD(s.id, 4) = 0 THEN 'ABSENT' ELSE 'PRESENT' END, CURRENT_TIMESTAMP, 0 FROM students s;

INSERT INTO teacher_attendance (teacher_id, attendance_date, status, check_in, check_out, created_at, version)
SELECT t.id, CURRENT_DATE - INTERVAL '1' DAY, 'PRESENT', TIME '07:45:00', TIME '14:30:00', CURRENT_TIMESTAMP, 0 FROM teachers t;

-- ---------- Examination ----------
INSERT INTO exams (name, exam_type, academic_year_id, class_id, start_date, end_date, published, created_at, version)
SELECT 'Half Yearly Examination', 'HALF_YEARLY', y.id, c.id, DATE '2026-09-21', DATE '2026-09-30', FALSE, CURRENT_TIMESTAMP, 0
FROM academic_years y, classes c WHERE y.name = '2026-27' AND c.name IN ('Class 6', 'Class 8', 'Class 10');

-- ---------- Timetable (Class 8 A, Monday) ----------
INSERT INTO timetables (section_id, day_of_week, period_number, start_time, end_time, subject_id, teacher_id, room_no, created_at, version)
SELECT sec.id, 'MONDAY', d.period, d.st, d.et, sub.id, t.id, '201', CURRENT_TIMESTAMP, 0
FROM (SELECT 1 AS period, TIME '08:00:00' AS st, TIME '08:40:00' AS et, 'MAT' AS code, 'EMP-0001' AS emp
      UNION ALL SELECT 2, TIME '08:40:00', TIME '09:20:00', 'SCI', 'EMP-0002'
      UNION ALL SELECT 3, TIME '09:20:00', TIME '10:00:00', 'ENG', 'EMP-0003'
      UNION ALL SELECT 4, TIME '10:20:00', TIME '11:00:00', 'SST', 'EMP-0004'
      UNION ALL SELECT 5, TIME '11:00:00', TIME '11:40:00', 'HIN', 'EMP-0005') d
JOIN classes c ON c.name = 'Class 8'
JOIN sections sec ON sec.class_id = c.id AND sec.name = 'A'
JOIN subjects sub ON sub.class_id = c.id AND sub.code = d.code
JOIN employees e ON e.employee_code = d.emp
JOIN teachers t ON t.employee_id = e.id;

-- ---------- Library ----------
INSERT INTO books (isbn, title, author, publisher, category, edition, published_year, total_copies, available_copies, rack_number, price, created_at, version) VALUES
 ('9788174504937', 'Wings of Fire', 'A. P. J. Abdul Kalam', 'Universities Press', 'Biography', '1st', 1999, 5, 4, 'B-01', 350.00, CURRENT_TIMESTAMP, 0),
 ('9780143031031', 'Malgudi Days', 'R. K. Narayan', 'Penguin', 'Fiction', 'Reprint', 2006, 4, 4, 'F-03', 299.00, CURRENT_TIMESTAMP, 0),
 ('9789352601837', 'Mathematics Textbook for Class 8', 'NCERT', 'NCERT', 'Textbook', '2024', 2024, 20, 20, 'T-08', 65.00, CURRENT_TIMESTAMP, 0),
 ('9789352601844', 'Science Textbook for Class 8', 'NCERT', 'NCERT', 'Textbook', '2024', 2024, 20, 19, 'T-08', 70.00, CURRENT_TIMESTAMP, 0),
 ('9780143333623', 'The Discovery of India', 'Jawaharlal Nehru', 'Penguin', 'History', 'Reprint', 2008, 3, 3, 'H-02', 499.00, CURRENT_TIMESTAMP, 0),
 ('9788129115300', 'Godan', 'Munshi Premchand', 'Rupa', 'Hindi Literature', 'Reprint', 2010, 3, 3, 'L-04', 195.00, CURRENT_TIMESTAMP, 0),
 ('9780140449136', 'Panchatantra', 'Vishnu Sharma', 'Penguin Classics', 'Fiction', 'Reprint', 2006, 6, 6, 'F-01', 250.00, CURRENT_TIMESTAMP, 0),
 ('9789389211627', 'Computer Applications Class 10', 'Sumita Arora', 'Dhanpat Rai', 'Textbook', '2025', 2025, 10, 10, 'T-10', 425.00, CURRENT_TIMESTAMP, 0);

INSERT INTO book_issues (book_id, student_id, issue_date, due_date, fine_amount, fine_paid, status, created_at, version)
SELECT b.id, s.id, CURRENT_DATE - INTERVAL '20' DAY, CURRENT_DATE - INTERVAL '6' DAY, 0, FALSE, 'ISSUED', CURRENT_TIMESTAMP, 0
FROM books b, students s WHERE b.isbn = '9788174504937' AND s.admission_no = 'ADM202600001';
INSERT INTO book_issues (book_id, student_id, issue_date, due_date, fine_amount, fine_paid, status, created_at, version)
SELECT b.id, s.id, CURRENT_DATE - INTERVAL '5' DAY, CURRENT_DATE + INTERVAL '9' DAY, 0, FALSE, 'ISSUED', CURRENT_TIMESTAMP, 0
FROM books b, students s WHERE b.isbn = '9789352601844' AND s.admission_no = 'ADM202600004';

-- ---------- Transport ----------
INSERT INTO vehicles (registration_number, vehicle_type, model, capacity, driver_name, driver_phone, driver_license_no, insurance_expiry, fitness_expiry, active, created_at, version) VALUES
 ('DL1PC1234', 'BUS', 'Tata Starbus 40', 40, 'Ram Prasad', '9811100001', 'DL0420110012345', '2027-03-31', '2027-01-15', TRUE, CURRENT_TIMESTAMP, 0),
 ('DL1PD5678', 'VAN', 'Force Traveller', 16, 'Shyam Lal', '9811100002', 'DL0420150067890', '2027-06-30', '2027-02-28', TRUE, CURRENT_TIMESTAMP, 0);

INSERT INTO routes (route_code, name, start_point, end_point, stops, distance_km, monthly_fee, vehicle_id, created_at, version)
SELECT 'R-01', 'Dwarka Route', 'Dwarka Sec 22', 'School', 'Sec 22, Sec 12, Sec 7, Sec 6, Sec 3', 14.5, 1800, id, CURRENT_TIMESTAMP, 0 FROM vehicles WHERE registration_number = 'DL1PC1234';
INSERT INTO routes (route_code, name, start_point, end_point, stops, distance_km, monthly_fee, vehicle_id, created_at, version)
SELECT 'R-02', 'Janakpuri Route', 'Vikaspuri', 'School', 'Vikaspuri, Janakpuri C-Block, Uttam Nagar, Palam', 18.0, 2100, id, CURRENT_TIMESTAMP, 0 FROM vehicles WHERE registration_number = 'DL1PD5678';

INSERT INTO student_transport (student_id, route_id, pickup_point, start_date, active, created_at, version)
SELECT s.id, r.id, d.pickup, DATE '2026-04-10', TRUE, CURRENT_TIMESTAMP, 0
FROM (SELECT 'ADM202600001' AS adm, 'R-01' AS route, 'Sec 7' AS pickup
      UNION ALL SELECT 'ADM202600006', 'R-01', 'Sec 12'
      UNION ALL SELECT 'ADM202600002', 'R-02', 'Janakpuri C-Block'
      UNION ALL SELECT 'ADM202600009', 'R-02', 'Vikaspuri') d
JOIN students s ON s.admission_no = d.adm JOIN routes r ON r.route_code = d.route;

-- ---------- Salary ----------
INSERT INTO salary_structure (employee_id, basic_pay, hra, da, conveyance, other_allowances, pf_deduction, professional_tax, tds, other_deductions, effective_from, created_at, version)
SELECT id,
       CASE WHEN employee_type = 'TEACHING' THEN 45000 ELSE 30000 END,
       CASE WHEN employee_type = 'TEACHING' THEN 18000 ELSE 12000 END,
       CASE WHEN employee_type = 'TEACHING' THEN 9000 ELSE 6000 END,
       1600, 2000,
       CASE WHEN employee_type = 'TEACHING' THEN 5400 ELSE 3600 END,
       200,
       CASE WHEN employee_type = 'TEACHING' THEN 3500 ELSE 1200 END,
       0, DATE '2026-04-01', CURRENT_TIMESTAMP, 0
FROM employees;

-- ---------- Notices ----------
INSERT INTO notices (title, content, audience, publish_date, expiry_date, pinned, created_at, version) VALUES
 ('Winter vacation schedule', 'The school will remain closed for winter vacation from 25 December to 5 January. Classes resume on 6 January.', 'ALL', CURRENT_DATE - INTERVAL '2' DAY, CURRENT_DATE + INTERVAL '20' DAY, TRUE, CURRENT_TIMESTAMP, 0),
 ('Parent-teacher meeting', 'PTM for Classes 6 to 10 will be held on Saturday from 9:00 AM to 12:30 PM. Report cards of the half-yearly examination will be shared.', 'PARENTS', CURRENT_DATE - INTERVAL '1' DAY, CURRENT_DATE + INTERVAL '10' DAY, FALSE, CURRENT_TIMESTAMP, 0),
 ('Annual sports day', 'Annual sports day will be held in the second week of January. Students interested in track events should register with their PE teacher.', 'STUDENTS', CURRENT_DATE - INTERVAL '3' DAY, NULL, FALSE, CURRENT_TIMESTAMP, 0),
 ('Staff meeting', 'All teaching staff are requested to attend the academic planning meeting in the conference room on Friday at 2:30 PM.', 'TEACHERS', CURRENT_DATE, CURRENT_DATE + INTERVAL '5' DAY, FALSE, CURRENT_TIMESTAMP, 0);
