-- =====================================================================
-- SmartSchool ERP - core schema (MySQL 8, InnoDB, utf8mb4)
-- Every table carries id, created_at, updated_at and version (optimistic lock).
-- =====================================================================

-- ---------- Administration ----------
CREATE TABLE schools (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    code            VARCHAR(30)  NOT NULL,
    board           VARCHAR(40),
    affiliation_no  VARCHAR(50),
    address         VARCHAR(255),
    city            VARCHAR(80),
    state           VARCHAR(80),
    pincode         VARCHAR(10),
    phone           VARCHAR(20),
    email           VARCHAR(120),
    website         VARCHAR(150),
    principal_name  VARCHAR(120),
    logo_url        VARCHAR(255),
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_school_code UNIQUE (code)
);

CREATE TABLE academic_years (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(20) NOT NULL,
    start_date  DATE NOT NULL,
    end_date    DATE NOT NULL,
    is_current  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6),
    version     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_academic_year_name UNIQUE (name)
);

-- ---------- Authentication ----------
CREATE TABLE roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(40) NOT NULL,
    description VARCHAR(150),
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6),
    version     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_role_name UNIQUE (name)
);

CREATE TABLE users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(60)  NOT NULL,
    password       VARCHAR(100) NOT NULL,
    full_name      VARCHAR(120) NOT NULL,
    email          VARCHAR(120),
    phone          VARCHAR(20),
    enabled        BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at  DATETIME(6),
    created_at     DATETIME(6) NOT NULL,
    updated_at     DATETIME(6),
    version        BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_username UNIQUE (username),
    CONSTRAINT uk_user_email UNIQUE (email)
);

CREATE TABLE user_roles (
    user_id  BIGINT NOT NULL,
    role_id  BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

-- ---------- Teacher / Employee ----------
CREATE TABLE employees (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code  VARCHAR(30) NOT NULL,
    first_name     VARCHAR(60) NOT NULL,
    last_name      VARCHAR(60),
    gender         VARCHAR(10) NOT NULL,
    date_of_birth  DATE,
    phone          VARCHAR(20) NOT NULL,
    email          VARCHAR(120),
    address        VARCHAR(255),
    designation    VARCHAR(80) NOT NULL,
    department     VARCHAR(80),
    employee_type  VARCHAR(20) NOT NULL,
    joining_date   DATE NOT NULL,
    status         VARCHAR(20) NOT NULL,
    user_id        BIGINT,
    created_at     DATETIME(6) NOT NULL,
    updated_at     DATETIME(6),
    version        BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT uk_employee_user UNIQUE (user_id),
    CONSTRAINT fk_employee_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_employee_name ON employees (first_name, last_name);

CREATE TABLE teachers (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id       BIGINT NOT NULL,
    qualification     VARCHAR(120),
    specialization    VARCHAR(120),
    experience_years  INT,
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_teacher_employee UNIQUE (employee_id),
    CONSTRAINT fk_teacher_employee FOREIGN KEY (employee_id) REFERENCES employees (id)
);

-- ---------- Academic ----------
CREATE TABLE classes (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(40) NOT NULL,
    numeric_level  INT NOT NULL,
    description    VARCHAR(255),
    created_at     DATETIME(6) NOT NULL,
    updated_at     DATETIME(6),
    version        BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_class_name UNIQUE (name)
);

CREATE TABLE sections (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(10) NOT NULL,
    class_id          BIGINT NOT NULL,
    class_teacher_id  BIGINT,
    capacity          INT NOT NULL DEFAULT 40,
    room_no           VARCHAR(20),
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_section_class_name UNIQUE (class_id, name),
    CONSTRAINT fk_section_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT fk_section_teacher FOREIGN KEY (class_teacher_id) REFERENCES teachers (id) ON DELETE SET NULL
);

CREATE TABLE subjects (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80) NOT NULL,
    code        VARCHAR(20) NOT NULL,
    class_id    BIGINT NOT NULL,
    max_marks   DECIMAL(6,2) NOT NULL DEFAULT 100,
    pass_marks  DECIMAL(6,2) NOT NULL DEFAULT 33,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6),
    version     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_subject_class_code UNIQUE (class_id, code),
    CONSTRAINT fk_subject_class FOREIGN KEY (class_id) REFERENCES classes (id)
);

-- ---------- Student ----------
CREATE TABLE parents (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    father_name      VARCHAR(120),
    mother_name      VARCHAR(120),
    guardian_name    VARCHAR(120),
    primary_phone    VARCHAR(20) NOT NULL,
    secondary_phone  VARCHAR(20),
    email            VARCHAR(120),
    occupation       VARCHAR(100),
    address          VARCHAR(255),
    user_id          BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6),
    version          BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_parent_user UNIQUE (user_id),
    CONSTRAINT fk_parent_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_parent_phone ON parents (primary_phone);

CREATE TABLE students (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    admission_no    VARCHAR(30) NOT NULL,
    first_name      VARCHAR(60) NOT NULL,
    last_name       VARCHAR(60),
    date_of_birth   DATE NOT NULL,
    gender          VARCHAR(10) NOT NULL,
    blood_group     VARCHAR(5),
    phone           VARCHAR(20),
    email           VARCHAR(120),
    address         VARCHAR(255),
    city            VARCHAR(80),
    state           VARCHAR(80),
    pincode         VARCHAR(10),
    admission_date  DATE NOT NULL,
    section_id      BIGINT NOT NULL,
    roll_number     INT,
    parent_id       BIGINT,
    user_id         BIGINT,
    status          VARCHAR(20) NOT NULL,
    photo_url       VARCHAR(255),
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_student_admission_no UNIQUE (admission_no),
    CONSTRAINT uk_student_section_roll UNIQUE (section_id, roll_number),
    CONSTRAINT uk_student_user UNIQUE (user_id),
    CONSTRAINT fk_student_section FOREIGN KEY (section_id) REFERENCES sections (id),
    CONSTRAINT fk_student_parent FOREIGN KEY (parent_id) REFERENCES parents (id) ON DELETE SET NULL,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_student_name ON students (first_name, last_name);
CREATE INDEX idx_student_status ON students (status);

CREATE TABLE admissions (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_no    VARCHAR(30) NOT NULL,
    student_id        BIGINT NOT NULL,
    academic_year_id  BIGINT NOT NULL,
    class_id          BIGINT NOT NULL,
    admission_date    DATE NOT NULL,
    status            VARCHAR(20) NOT NULL,
    previous_school   VARCHAR(150),
    remarks           VARCHAR(500),
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_admission_application UNIQUE (application_no),
    CONSTRAINT uk_admission_student UNIQUE (student_id),
    CONSTRAINT fk_admission_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_admission_year FOREIGN KEY (academic_year_id) REFERENCES academic_years (id),
    CONSTRAINT fk_admission_class FOREIGN KEY (class_id) REFERENCES classes (id)
);

-- ---------- Attendance ----------
CREATE TABLE student_attendance (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id       BIGINT NOT NULL,
    attendance_date  DATE NOT NULL,
    status           VARCHAR(20) NOT NULL,
    remarks          VARCHAR(255),
    marked_by        BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6),
    version          BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_student_attendance_day UNIQUE (student_id, attendance_date),
    CONSTRAINT fk_student_attendance_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_student_attendance_user FOREIGN KEY (marked_by) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_student_attendance_date ON student_attendance (attendance_date);

CREATE TABLE teacher_attendance (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id       BIGINT NOT NULL,
    attendance_date  DATE NOT NULL,
    status           VARCHAR(20) NOT NULL,
    check_in         TIME,
    check_out        TIME,
    remarks          VARCHAR(255),
    marked_by        BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6),
    version          BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_teacher_attendance_day UNIQUE (teacher_id, attendance_date),
    CONSTRAINT fk_teacher_attendance_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id) ON DELETE CASCADE,
    CONSTRAINT fk_teacher_attendance_user FOREIGN KEY (marked_by) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_teacher_attendance_date ON teacher_attendance (attendance_date);

-- ---------- Fees ----------
CREATE TABLE fee_structure (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id          BIGINT NOT NULL,
    academic_year_id  BIGINT NOT NULL,
    fee_type          VARCHAR(30) NOT NULL,
    amount            DECIMAL(12,2) NOT NULL,
    due_date          DATE NOT NULL,
    description       VARCHAR(255),
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_fee_structure UNIQUE (class_id, academic_year_id, fee_type),
    CONSTRAINT fk_fee_structure_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT fk_fee_structure_year FOREIGN KEY (academic_year_id) REFERENCES academic_years (id),
    CONSTRAINT chk_fee_structure_amount CHECK (amount > 0)
);

CREATE TABLE fee_payments (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id         BIGINT NOT NULL,
    fee_structure_id   BIGINT NOT NULL,
    amount             DECIMAL(12,2) NOT NULL,
    payment_date       DATE NOT NULL,
    payment_mode       VARCHAR(20) NOT NULL,
    payment_reference  VARCHAR(64) NOT NULL,
    transaction_ref    VARCHAR(64),
    status             VARCHAR(20) NOT NULL,
    remarks            VARCHAR(255),
    collected_by       BIGINT,
    created_at         DATETIME(6) NOT NULL,
    updated_at         DATETIME(6),
    version            BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_fee_payment_reference UNIQUE (payment_reference),
    CONSTRAINT uk_fee_payment_txn UNIQUE (payment_mode, transaction_ref),
    CONSTRAINT fk_fee_payment_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_fee_payment_structure FOREIGN KEY (fee_structure_id) REFERENCES fee_structure (id),
    CONSTRAINT fk_fee_payment_user FOREIGN KEY (collected_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_fee_payment_amount CHECK (amount > 0)
);
CREATE INDEX idx_fee_payment_date ON fee_payments (payment_date);
CREATE INDEX idx_fee_payment_student ON fee_payments (student_id, fee_structure_id);

CREATE TABLE fee_receipts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_no  VARCHAR(30) NOT NULL,
    payment_id  BIGINT NOT NULL,
    issued_at   DATETIME(6) NOT NULL,
    issued_by   BIGINT,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6),
    version     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_fee_receipt_no UNIQUE (receipt_no),
    CONSTRAINT uk_fee_receipt_payment UNIQUE (payment_id),
    CONSTRAINT fk_fee_receipt_payment FOREIGN KEY (payment_id) REFERENCES fee_payments (id),
    CONSTRAINT fk_fee_receipt_user FOREIGN KEY (issued_by) REFERENCES users (id) ON DELETE SET NULL
);

-- ---------- Examination ----------
CREATE TABLE exams (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(100) NOT NULL,
    exam_type         VARCHAR(20) NOT NULL,
    academic_year_id  BIGINT NOT NULL,
    class_id          BIGINT NOT NULL,
    start_date        DATE NOT NULL,
    end_date          DATE NOT NULL,
    published         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_exam UNIQUE (name, academic_year_id, class_id),
    CONSTRAINT fk_exam_year FOREIGN KEY (academic_year_id) REFERENCES academic_years (id),
    CONSTRAINT fk_exam_class FOREIGN KEY (class_id) REFERENCES classes (id)
);

CREATE TABLE marks (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id         BIGINT NOT NULL,
    student_id      BIGINT NOT NULL,
    subject_id      BIGINT NOT NULL,
    marks_obtained  DECIMAL(6,2),
    max_marks       DECIMAL(6,2) NOT NULL,
    absent          BOOLEAN NOT NULL DEFAULT FALSE,
    grade           VARCHAR(5),
    remarks         VARCHAR(255),
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_mark UNIQUE (exam_id, student_id, subject_id),
    CONSTRAINT fk_mark_exam FOREIGN KEY (exam_id) REFERENCES exams (id) ON DELETE CASCADE,
    CONSTRAINT fk_mark_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_mark_subject FOREIGN KEY (subject_id) REFERENCES subjects (id)
);

CREATE TABLE results (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id         BIGINT NOT NULL,
    student_id      BIGINT NOT NULL,
    total_obtained  DECIMAL(8,2) NOT NULL,
    total_max       DECIMAL(8,2) NOT NULL,
    percentage      DECIMAL(5,2) NOT NULL,
    grade           VARCHAR(5),
    class_rank      INT,
    status          VARCHAR(10) NOT NULL,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_result UNIQUE (exam_id, student_id),
    CONSTRAINT fk_result_exam FOREIGN KEY (exam_id) REFERENCES exams (id) ON DELETE CASCADE,
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE
);

-- ---------- Timetable ----------
CREATE TABLE timetables (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    section_id     BIGINT NOT NULL,
    day_of_week    VARCHAR(10) NOT NULL,
    period_number  INT NOT NULL,
    start_time     TIME NOT NULL,
    end_time       TIME NOT NULL,
    subject_id     BIGINT NOT NULL,
    teacher_id     BIGINT,
    room_no        VARCHAR(20),
    created_at     DATETIME(6) NOT NULL,
    updated_at     DATETIME(6),
    version        BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_timetable_section_slot UNIQUE (section_id, day_of_week, period_number),
    CONSTRAINT uk_timetable_teacher_slot UNIQUE (teacher_id, day_of_week, period_number),
    CONSTRAINT fk_timetable_section FOREIGN KEY (section_id) REFERENCES sections (id) ON DELETE CASCADE,
    CONSTRAINT fk_timetable_subject FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_timetable_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id) ON DELETE SET NULL
);

-- ---------- Library ----------
CREATE TABLE books (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn              VARCHAR(20) NOT NULL,
    title             VARCHAR(200) NOT NULL,
    author            VARCHAR(150) NOT NULL,
    publisher         VARCHAR(150),
    category          VARCHAR(60),
    edition           VARCHAR(30),
    published_year    INT,
    total_copies      INT NOT NULL,
    available_copies  INT NOT NULL,
    rack_number       VARCHAR(20),
    price             DECIMAL(10,2),
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_book_isbn UNIQUE (isbn),
    CONSTRAINT chk_book_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
);
CREATE INDEX idx_book_title ON books (title);

CREATE TABLE book_issues (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id      BIGINT NOT NULL,
    student_id   BIGINT,
    employee_id  BIGINT,
    issue_date   DATE NOT NULL,
    due_date     DATE NOT NULL,
    return_date  DATE,
    fine_amount  DECIMAL(10,2) NOT NULL DEFAULT 0,
    fine_paid    BOOLEAN NOT NULL DEFAULT FALSE,
    status       VARCHAR(20) NOT NULL,
    issued_by    BIGINT,
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6),
    version      BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_book_issue_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT fk_book_issue_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_book_issue_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE,
    CONSTRAINT fk_book_issue_user FOREIGN KEY (issued_by) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_book_issue_status ON book_issues (status, due_date);

-- ---------- Transport ----------
CREATE TABLE vehicles (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_number  VARCHAR(20) NOT NULL,
    vehicle_type         VARCHAR(20) NOT NULL,
    model                VARCHAR(80),
    capacity             INT NOT NULL,
    driver_name          VARCHAR(120) NOT NULL,
    driver_phone         VARCHAR(20) NOT NULL,
    driver_license_no    VARCHAR(30),
    insurance_expiry     DATE,
    fitness_expiry       DATE,
    active               BOOLEAN NOT NULL DEFAULT TRUE,
    created_at           DATETIME(6) NOT NULL,
    updated_at           DATETIME(6),
    version              BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_vehicle_registration UNIQUE (registration_number)
);

CREATE TABLE routes (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_code   VARCHAR(20) NOT NULL,
    name         VARCHAR(120) NOT NULL,
    start_point  VARCHAR(120) NOT NULL,
    end_point    VARCHAR(120) NOT NULL,
    stops        VARCHAR(1000),
    distance_km  DECIMAL(6,2),
    monthly_fee  DECIMAL(10,2) NOT NULL,
    vehicle_id   BIGINT,
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6),
    version      BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_route_code UNIQUE (route_code),
    CONSTRAINT fk_route_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id) ON DELETE SET NULL
);

CREATE TABLE student_transport (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id    BIGINT NOT NULL,
    route_id      BIGINT NOT NULL,
    pickup_point  VARCHAR(120) NOT NULL,
    start_date    DATE NOT NULL,
    end_date      DATE,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6),
    version       BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_student_transport_student UNIQUE (student_id),
    CONSTRAINT fk_student_transport_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_student_transport_route FOREIGN KEY (route_id) REFERENCES routes (id)
);

-- ---------- Salary ----------
CREATE TABLE salary_structure (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id       BIGINT NOT NULL,
    basic_pay         DECIMAL(12,2) NOT NULL DEFAULT 0,
    hra               DECIMAL(12,2) NOT NULL DEFAULT 0,
    da                DECIMAL(12,2) NOT NULL DEFAULT 0,
    conveyance        DECIMAL(12,2) NOT NULL DEFAULT 0,
    other_allowances  DECIMAL(12,2) NOT NULL DEFAULT 0,
    pf_deduction      DECIMAL(12,2) NOT NULL DEFAULT 0,
    professional_tax  DECIMAL(12,2) NOT NULL DEFAULT 0,
    tds               DECIMAL(12,2) NOT NULL DEFAULT 0,
    other_deductions  DECIMAL(12,2) NOT NULL DEFAULT 0,
    effective_from    DATE NOT NULL,
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6),
    version           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_salary_structure_employee UNIQUE (employee_id),
    CONSTRAINT fk_salary_structure_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE
);

CREATE TABLE salary_payments (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id        BIGINT NOT NULL,
    salary_month       VARCHAR(7) NOT NULL,
    working_days       INT NOT NULL,
    paid_days          INT NOT NULL,
    gross_amount       DECIMAL(12,2) NOT NULL,
    deductions         DECIMAL(12,2) NOT NULL,
    net_amount         DECIMAL(12,2) NOT NULL,
    payment_date       DATE NOT NULL,
    payment_mode       VARCHAR(20) NOT NULL,
    payment_reference  VARCHAR(64) NOT NULL,
    status             VARCHAR(20) NOT NULL,
    remarks            VARCHAR(255),
    paid_by            BIGINT,
    created_at         DATETIME(6) NOT NULL,
    updated_at         DATETIME(6),
    version            BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_salary_employee_month UNIQUE (employee_id, salary_month),
    CONSTRAINT uk_salary_payment_reference UNIQUE (payment_reference),
    CONSTRAINT fk_salary_payment_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT fk_salary_payment_user FOREIGN KEY (paid_by) REFERENCES users (id) ON DELETE SET NULL
);

-- ---------- Notification ----------
CREATE TABLE notices (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(200) NOT NULL,
    content       VARCHAR(4000) NOT NULL,
    audience      VARCHAR(20) NOT NULL,
    publish_date  DATE NOT NULL,
    expiry_date   DATE,
    pinned        BOOLEAN NOT NULL DEFAULT FALSE,
    posted_by     BIGINT,
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6),
    version       BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_notice_user FOREIGN KEY (posted_by) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_notice_publish ON notices (publish_date);

CREATE TABLE notifications (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    title       VARCHAR(150) NOT NULL,
    message     VARCHAR(500) NOT NULL,
    link        VARCHAR(255),
    seen        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6),
    version     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
CREATE INDEX idx_notification_user ON notifications (user_id, seen);

CREATE TABLE audit_logs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(60) NOT NULL,
    action       VARCHAR(40) NOT NULL,
    entity_name  VARCHAR(60) NOT NULL,
    entity_id    BIGINT,
    details      VARCHAR(1000),
    ip_address   VARCHAR(45),
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6),
    version      BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_audit_created ON audit_logs (created_at);
CREATE INDEX idx_audit_entity ON audit_logs (entity_name, entity_id);
