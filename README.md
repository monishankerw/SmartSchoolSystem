# SmartSchool ERP – School Management System

A complete, secure and responsive school ERP for small and medium-sized Indian schools, built with
**Java 17, Spring Boot 3.5, Spring MVC, Spring Security 6, Spring Data JPA/Hibernate, MySQL 8, Flyway, JSP/JSTL,
Bootstrap 5, Chart.js, OpenPDF and Apache POI**, packaged as an executable **WAR**.

## Features

| Module | What it does |
|--------|--------------|
| Login & roles | Form login, BCrypt (cost 12), 7 roles (Admin, Principal, Teacher, Student, Parent, Accountant, Librarian), URL + method-level authorization, session-fixation protection, CSRF, CSP and security headers |
| Students | Admission with auto admission/roll numbers, sibling detection by parent mobile, section capacity checks, search / filter / sort / pagination, profile, Excel export, portal-login creation |
| Teachers & employees | Staff records, teacher profiles, class-teacher sections, timetable per teacher, login creation |
| Classes, sections, subjects | Class levels, sections with class teacher and capacity, subjects per class with max/pass marks |
| Attendance | Daily student attendance sheet per section (mark-all, absent alerts to parents), staff attendance with check-in/out, monthly reports + Excel |
| Fees | Fee structure per class/year, collection with **duplicate-payment protection** (idempotency key + unique constraints + row lock), receipts (HTML + PDF, amount in words), cancellation with audit, pending-fee report + Excel |
| Examinations | Exams, marks entry per subject, CBSE-style grading, publish results with ranks, PDF report cards, Excel results |
| Timetable | Weekly grid per section, clash detection for section and teacher slots |
| Library | Books catalogue, issue/return with loan limits, overdue fines, lost books |
| Transport | Vehicles (insurance/fitness expiry alerts), routes, student assignment with capacity checks |
| Salary | Salary structure (earnings/deductions), monthly payroll with attendance-based proration, one payment per employee per month, PDF payslips |
| Notices & notifications | Audience-targeted notice board, in-app notifications (bell) |
| Parent & student portals | Attendance, results & report cards, fees & receipts, timetable, library – with strict ownership checks |
| Dashboard | KPI cards, monthly fee collection, attendance trend, class strength, gender ratio, notices |
| Administration | Users & roles, school profile, academic years, audit log of every change and login |

UI: collapsible sidebar, dark mode, toasts, confirmation dialogs, printable receipts, mobile-friendly layout.

## Architecture

```
Browser (JSP + Bootstrap + JS)
   │
Spring Security (form login, roles, CSRF, CSP)
   │
Controllers (Spring MVC)  ── DTOs / Bean Validation / Mappers
   │
Services (business rules, @Transactional, audit)
   │
Repositories (Spring Data JPA, fetch joins, pessimistic locks)
   │
MySQL 8 (Flyway migrations: db/migration, demo data: db/demo)
```

```
src/main/java/com/school/
├── SchoolApplication.java
├── config/       AppProperties, WebMvcConfig, GlobalModelAttributes, DataInitializer
├── security/     SecurityConfig, SecurityUser, CustomUserDetailsService, LoginSuccessHandler, CurrentUserService
├── controller/   one controller per module
├── service/      business logic, PDF generators
├── repository/   Spring Data repositories
├── entity/       JPA entities (+ enums)
├── dto/          form objects and view models
├── mapper/       entity <-> form mapping
├── exception/    BusinessException, ResourceNotFoundException, GlobalExceptionHandler
└── utility/      paging, Excel, PDF, grading, amount in words, JSON
src/main/resources/
├── application.properties, application-demo.properties
├── db/migration/ V1__schema.sql (33 tables), V2__reference_data.sql
├── db/demo/      V100__demo_data.sql (sample school data)
└── static/       css, js, images
src/main/webapp/WEB-INF/
├── views/        JSP pages per module (+ common layout)
└── tags/         reusable JSP tag files (field, pagination, sortLink, statusBadge)
deploy/           nginx, systemd, install / backup / restore scripts
docs/DEPLOYMENT.md AWS EC2 guide
```

## Database

Normalised MySQL schema with primary keys, foreign keys, unique constraints, check constraints, indexes and an
optimistic-locking `version` column on every table. Tables: `users, roles, user_roles, students, parents, admissions,
teachers, employees, classes, sections, subjects, student_attendance, teacher_attendance, fee_structure,
fee_payments, fee_receipts, exams, marks, results, timetables, books, book_issues, vehicles, routes,
student_transport, salary_structure, salary_payments, notices, notifications, schools, academic_years, audit_logs`.

Flyway applies the scripts on startup; Hibernate runs with `ddl-auto=validate` so entity/schema drift fails fast.

## Run locally

### Prerequisites
* JDK 17 (newer JDKs also work for running), Maven 3.9+
* MySQL 8 (or Docker)

### Option A – Docker Compose (app + MySQL)
```bash
cp .env.example .env        # edit the passwords
docker compose up -d --build
open http://localhost:8080
```
Add `SPRING_PROFILES_ACTIVE=demo`, `APP_DEMO_USERS=true` and `APP_DEMO_PASSWORD=...` to `.env` to load sample data.

### Option B – Maven + local MySQL
```sql
CREATE DATABASE school_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'school_app'@'localhost' IDENTIFIED BY 'a-strong-password';
GRANT ALL PRIVILEGES ON school_management.* TO 'school_app'@'localhost';
```
```bash
export DB_USERNAME=school_app
export DB_PASSWORD='a-strong-password'
export APP_ADMIN_PASSWORD='Admin@12345'      # first administrator (username: admin)
# optional sample data + demo logins:
export SPRING_PROFILES_ACTIVE=demo APP_DEMO_PASSWORD='Demo@12345'

mvn clean package
java -jar target/school-management-system.war
```
Open http://localhost:8080 and sign in as `admin`. With the demo profile you can also sign in as
`principal`, `teacher`, `accountant`, `librarian`, `student` and `parent` (password = `APP_DEMO_PASSWORD`).

### Option C – no MySQL (UI development)
Runs on in-memory H2 with demo data at http://localhost:8090 (admin / Admin@12345, demo users / Demo@12345):
```bash
mvn spring-boot:test-run -Dspring-boot.run.main-class=com.school.LocalDevApplication
```

## Configuration (environment variables)

| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_URL` | `jdbc:mysql://localhost:3306/school_management?...` | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / empty | Database credentials |
| `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` / `APP_ADMIN_EMAIL` | `admin` / – / – | First admin, created only if no users exist |
| `SPRING_PROFILES_ACTIVE` | – | `demo` loads sample data |
| `APP_DEMO_USERS` / `APP_DEMO_PASSWORD` | `false` / – | Demo logins for each role |
| `COOKIE_SECURE` | `false` | Set `true` behind HTTPS |
| `JPA_DDL_AUTO` | `validate` | Schema validation mode |
| `LIBRARY_LOAN_DAYS`, `LIBRARY_FINE_PER_DAY`, `LIBRARY_MAX_BOOKS` | 14, 2.00, 3 | Library rules |
| `SERVER_PORT` | 8080 | HTTP port |

## Tests

```bash
mvn clean verify
```
* Unit tests (JUnit 5 + Mockito): services and utilities (`*Test`, Surefire)
* Integration tests (`*IT`, Failsafe): full Spring context on H2 with Flyway + demo data, MockMvc with Spring Security
  (role checks, CSRF, validation, duplicate payments, concurrent fee collection, PDF/Excel generation)

## Security notes

* Passwords: BCrypt(12); minimum 8 characters with letters and digits; no password is hard-coded.
* Authorization: URL rules in `SecurityConfig` + `@PreAuthorize` per endpoint + ownership checks in the portal.
* CSRF tokens on every form; logout is POST-only.
* XSS: all user data rendered with `<c:out>` / Spring form tags; strict CSP (no inline scripts); chart data is JSON
  with `<`, `>`, `&` escaped; Excel cells are protected against formula injection.
* SQL injection: only parameterised JPQL; sort fields are whitelisted.
* Fee integrity: idempotency key per form (unique), pessimistic lock on the student row, unique transaction
  reference per payment mode, DB check constraints, cancellations instead of deletes, full audit trail.
* Sessions: HttpOnly + SameSite cookies, session-fixation protection, 30 min timeout.

## Deployment

See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) for AWS EC2 (Docker, Nginx, Let's Encrypt, systemd, backups,
CloudWatch, GitHub Actions, RDS option and cost estimate).
