# REST API

Every feature of the web pages is also available as JSON under `/api`. The API uses the same services as the pages, so the
rules, roles and the separation of schools are the same.

## Signing in

```bash
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -H 'X-School-Code: YOUR-CODE' \
  -d '{"username":"admin","password":"..."}'
```

The answer has an `accessToken`. Send it with every other call: `Authorization: Bearer <accessToken>`. The token belongs to
one school; `X-School-Code` is only needed for calls without a token. The owner signs in with the code `OWNER`.

## Rules

* Dates are `2026-12-31`, months `2026-12`, times `08:40`.
* Lists with pages take `page` (from 0) and `size` (up to 100) and answer `items`, `page`, `size`, `totalItems`, `totalPages`.
* `201` created, `204` done without an answer, `400` invalid (`errors` names each field), `401` sign in, `403` not allowed,
  `404` not found (also for another school's records), `409` already exists.
* `temporaryPassword` is shown once and is `null` when you chose the password.
* Field names and checks of each body are in the class named in the last column (`src/main/java/com/school/dto`).

## Calls

### Sign in

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| POST | `/api/auth/register` | Anybody | `RegistrationForm` |
| POST | `/api/auth/setup` | Anybody on the server itself, or with the `APP_ADMIN_EMAIL` address, while no school has an account; returns `setupId` and sends a code | `FirstAccountForm` |
| POST | `/api/auth/setup/owner` | Anybody on the server itself, or with the `APP_OWNER_EMAIL` address, while there is no Owner; returns `setupId` and sends a code | `FirstAccountForm` |
| POST | `/api/auth/setup/verify` | Whoever has the `setupId` and the code; creates the first administrator | `SetupCode` |
| POST | `/api/auth/setup/owner/verify` | Whoever has the `setupId` and the code; creates the Owner | `SetupCode` |
| POST | `/api/auth/forgot-password` | Anybody | `ForgotPasswordRequest` |
| POST | `/api/auth/reset-password` | Anybody | `ResetPasswordRequest` |
| POST | `/api/auth/otp/send` | Signed in |  |
| POST | `/api/auth/otp/verify` | Signed in | `OtpVerifyRequest` |
| POST | `/api/auth/login` | Anybody | `LoginRequest` |
| POST | `/api/auth/session` | The sign-in page (needs its CSRF header); starts a browser session and returns `redirect` | `LoginRequest` |
| POST | `/api/auth/refresh` | Anybody | `RefreshRequest` |
| GET | `/api/auth/me` | Signed in |  |

### Owner

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/owner/schools` | OWNER |  |
| POST | `/api/owner/schools` | OWNER | `SchoolRegistrationForm` |
| POST | `/api/owner/schools/{id}/pause` | OWNER |  |
| POST | `/api/owner/schools/{id}/resume` | OWNER |  |

### Logins by role

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/users` | ADMIN | ?q, page, size, sort |
| GET | `/api/users/{id}` | ADMIN |  |
| PUT | `/api/users/{id}` | ADMIN | `UserForm` |
| POST | `/api/users/{id}/toggle` | ADMIN |  |
| POST | `/api/users/register/student` | ADMIN | `RegisterStudentForm` |
| POST | `/api/users/register/parent` | ADMIN | `RegisterParentForm` |
| POST | `/api/users/register/teacher` | ADMIN | `RegisterEmployeeForm` |
| POST | `/api/users/register/employee` | ADMIN | `RegisterEmployeeForm` |
| POST | `/api/users/register/principal` | ADMIN | `RegisterOfficeForm` |
| POST | `/api/users/register/admin` | ADMIN | `RegisterOfficeForm` |
| GET | `/api/users/without-login` | ADMIN | ?type, q, page, size |
| POST | `/api/users/without-login/{type}/{id}` | ADMIN | ?role |

### Registration requests

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| POST | `/api/registration-requests` | Anybody | `AccountRequestForm` |
| GET | `/api/registration-requests` | ADMIN | ?page, size |
| POST | `/api/registration-requests/{id}/approve` | ADMIN | ?role |
| POST | `/api/registration-requests/{id}/reject` | ADMIN |  |

### Students

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/students` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT | ?q, classId, sectionId, status, page, size, sort |
| GET | `/api/students/{id}` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT |  |
| GET | `/api/students/{id}/fees` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT |  |
| POST | `/api/students` | ADMIN, PRINCIPAL | `StudentForm` |
| PUT | `/api/students/{id}` | ADMIN, PRINCIPAL | `StudentForm` |
| DELETE | `/api/students/{id}` | ADMIN |  |
| POST | `/api/students/{id}/logins` | ADMIN |  |

### Employees and teachers

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/employees` | ADMIN, PRINCIPAL, ACCOUNTANT | ?q, type, status, page, size, sort |
| GET | `/api/employees/{id}` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| POST | `/api/employees` | ADMIN, PRINCIPAL | `EmployeeForm` |
| PUT | `/api/employees/{id}` | ADMIN, PRINCIPAL | `EmployeeForm` |
| DELETE | `/api/employees/{id}` | ADMIN |  |
| GET | `/api/teachers` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT | ?q, page, size |
| GET | `/api/teachers/{id}` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT |  |

### Classes, sections, subjects

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/academics/classes` | ADMIN, PRINCIPAL, TEACHER |  |
| GET | `/api/academics/classes/{id}` | ADMIN, PRINCIPAL, TEACHER |  |
| POST | `/api/academics/classes` | ADMIN, PRINCIPAL | `SchoolClassForm` |
| PUT | `/api/academics/classes/{id}` | ADMIN, PRINCIPAL | `SchoolClassForm` |
| DELETE | `/api/academics/classes/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/academics/sections` | ADMIN, PRINCIPAL, TEACHER | ?classId |
| GET | `/api/academics/sections/{id}` | ADMIN, PRINCIPAL, TEACHER |  |
| POST | `/api/academics/sections` | ADMIN, PRINCIPAL | `SectionForm` |
| PUT | `/api/academics/sections/{id}` | ADMIN, PRINCIPAL | `SectionForm` |
| DELETE | `/api/academics/sections/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/academics/subjects` | ADMIN, PRINCIPAL, TEACHER | ?classId |
| GET | `/api/academics/subjects/{id}` | ADMIN, PRINCIPAL, TEACHER |  |
| POST | `/api/academics/subjects` | ADMIN, PRINCIPAL | `SubjectForm` |
| PUT | `/api/academics/subjects/{id}` | ADMIN, PRINCIPAL | `SubjectForm` |
| DELETE | `/api/academics/subjects/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/academics/teachers` | ADMIN, PRINCIPAL, TEACHER |  |

### Attendance

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/attendance/students` | ADMIN, PRINCIPAL, TEACHER | ?sectionId, date |
| PUT | `/api/attendance/students` | ADMIN, PRINCIPAL, TEACHER | `AttendanceSheetForm` |
| GET | `/api/attendance/students/report` | ADMIN, PRINCIPAL, TEACHER | ?sectionId, month |
| GET | `/api/attendance/teachers` | ADMIN, PRINCIPAL | ?date |
| PUT | `/api/attendance/teachers` | ADMIN, PRINCIPAL | `TeacherAttendanceSheetForm` |
| GET | `/api/attendance/teachers/report` | ADMIN, PRINCIPAL | ?month |

### Exams

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/exams` | ADMIN, PRINCIPAL, TEACHER | ?yearId, classId |
| GET | `/api/exams/{id}` | ADMIN, PRINCIPAL, TEACHER |  |
| POST | `/api/exams` | ADMIN, PRINCIPAL | `ExamForm` |
| PUT | `/api/exams/{id}` | ADMIN, PRINCIPAL | `ExamForm` |
| DELETE | `/api/exams/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/exams/{id}/marks-status` | ADMIN, PRINCIPAL, TEACHER |  |
| GET | `/api/exams/{id}/marks` | ADMIN, PRINCIPAL, TEACHER | ?subjectId |
| PUT | `/api/exams/{id}/marks` | ADMIN, PRINCIPAL, TEACHER | `MarksEntryForm` |
| POST | `/api/exams/{id}/publish` | ADMIN, PRINCIPAL |  |
| POST | `/api/exams/{id}/unpublish` | ADMIN |  |
| GET | `/api/exams/{id}/results` | ADMIN, PRINCIPAL, TEACHER |  |
| GET | `/api/exams/{id}/report-card/{studentId}` | ADMIN, PRINCIPAL, TEACHER |  |

### Timetable

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/timetable` | ADMIN, PRINCIPAL, TEACHER | ?sectionId |
| GET | `/api/timetable/teacher/{teacherId}` | ADMIN, PRINCIPAL, TEACHER |  |
| GET | `/api/timetable/my` | TEACHER |  |
| GET | `/api/timetable/{id}` | ADMIN, PRINCIPAL, TEACHER |  |
| POST | `/api/timetable` | ADMIN, PRINCIPAL | `TimetableForm` |
| PUT | `/api/timetable/{id}` | ADMIN, PRINCIPAL | `TimetableForm` |
| DELETE | `/api/timetable/{id}` | ADMIN, PRINCIPAL |  |

### Fees

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/fees/structure` | ADMIN, PRINCIPAL, ACCOUNTANT | ?yearId, classId |
| GET | `/api/fees/structure/{id}` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| POST | `/api/fees/structure` | ADMIN, ACCOUNTANT | `FeeStructureForm` |
| PUT | `/api/fees/structure/{id}` | ADMIN, ACCOUNTANT | `FeeStructureForm` |
| DELETE | `/api/fees/structure/{id}` | ADMIN, ACCOUNTANT |  |
| GET | `/api/fees/payments` | ADMIN, PRINCIPAL, ACCOUNTANT | ?q, from, to, page, size |
| POST | `/api/fees/payments` | ADMIN, ACCOUNTANT | `FeePaymentForm` |
| POST | `/api/fees/payments/{id}/cancel` | ADMIN | ?reason |
| GET | `/api/fees/payments/{id}/receipt` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| GET | `/api/fees/receipts/{id}/pdf` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| GET | `/api/fees/pending` | ADMIN, PRINCIPAL, ACCOUNTANT | ?classId |
| POST | `/api/fees/pending/remind` | ADMIN, ACCOUNTANT | ?classId |

### Salary

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/salary` | ADMIN, ACCOUNTANT | ?month |
| GET | `/api/salary/structures` | ADMIN, ACCOUNTANT |  |
| PUT | `/api/salary/structures` | ADMIN, ACCOUNTANT | `SalaryStructureForm` |
| POST | `/api/salary/payments` | ADMIN, ACCOUNTANT | `SalaryPaymentForm` |
| POST | `/api/salary/payments/{id}/cancel` | ADMIN | ?reason |
| GET | `/api/salary/payments/{id}` | ADMIN, ACCOUNTANT |  |
| GET | `/api/salary/payments/{id}/slip` | ADMIN, ACCOUNTANT |  |

### Library

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/library/books` | ADMIN, PRINCIPAL, LIBRARIAN | ?q, category, page, size, sort |
| GET | `/api/library/books/{id}` | ADMIN, PRINCIPAL, LIBRARIAN |  |
| POST | `/api/library/books` | ADMIN, LIBRARIAN | `BookForm` |
| PUT | `/api/library/books/{id}` | ADMIN, LIBRARIAN | `BookForm` |
| DELETE | `/api/library/books/{id}` | ADMIN, LIBRARIAN |  |
| GET | `/api/library/issues` | ADMIN, PRINCIPAL, LIBRARIAN | ?q, status, overdue, page, size |
| GET | `/api/library/issues/{id}` | ADMIN, PRINCIPAL, LIBRARIAN |  |
| POST | `/api/library/issues` | ADMIN, LIBRARIAN | `BookIssueForm` |
| POST | `/api/library/issues/{id}/return` | ADMIN, LIBRARIAN |  |
| POST | `/api/library/issues/{id}/lost` | ADMIN, LIBRARIAN |  |
| POST | `/api/library/issues/{id}/fine-paid` | ADMIN, LIBRARIAN |  |

### Transport

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/transport/vehicles` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| GET | `/api/transport/vehicles/{id}` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| POST | `/api/transport/vehicles` | ADMIN, PRINCIPAL | `VehicleForm` |
| PUT | `/api/transport/vehicles/{id}` | ADMIN, PRINCIPAL | `VehicleForm` |
| DELETE | `/api/transport/vehicles/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/transport/routes` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| GET | `/api/transport/routes/{id}` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| POST | `/api/transport/routes` | ADMIN, PRINCIPAL | `RouteForm` |
| PUT | `/api/transport/routes/{id}` | ADMIN, PRINCIPAL | `RouteForm` |
| DELETE | `/api/transport/routes/{id}` | ADMIN, PRINCIPAL |  |
| GET | `/api/transport/students` | ADMIN, PRINCIPAL, ACCOUNTANT | ?routeId |
| GET | `/api/transport/students/{id}` | ADMIN, PRINCIPAL, ACCOUNTANT |  |
| POST | `/api/transport/students` | ADMIN, PRINCIPAL | `StudentTransportForm` |
| PUT | `/api/transport/students/{id}` | ADMIN, PRINCIPAL | `StudentTransportForm` |
| POST | `/api/transport/students/{id}/deactivate` | ADMIN, PRINCIPAL |  |

### Notices

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/notices` | Signed in | ?q, page, size |
| GET | `/api/notices/{id}` | Signed in |  |
| POST | `/api/notices` | ADMIN, PRINCIPAL | `NoticeForm` |
| PUT | `/api/notices/{id}` | ADMIN, PRINCIPAL | `NoticeForm` |
| DELETE | `/api/notices/{id}` | ADMIN, PRINCIPAL |  |

### Own notifications and password

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/profile/notifications` | Signed in | ?page, size |
| POST | `/api/profile/notifications/{id}/read` | Signed in |  |
| POST | `/api/profile/notifications/read-all` | Signed in |  |
| PUT | `/api/profile/password` | Signed in | `PasswordChangeForm` |

### Student and parent portal

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/portal/children` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/attendance` | STUDENT, PARENT | ?month |
| GET | `/api/portal/children/{studentId}/results` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/results/{examId}/report-card` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/fees` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/payments` | STUDENT, PARENT |  |
| GET | `/api/portal/children/payments/{paymentId}/receipt` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/timetable` | STUDENT, PARENT |  |
| GET | `/api/portal/children/{studentId}/library` | STUDENT, PARENT |  |

### Dashboard, settings, audit

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/dashboard` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT, LIBRARIAN |  |
| GET | `/api/settings/school` | ADMIN |  |
| PUT | `/api/settings/school` | ADMIN | `SchoolForm` |
| GET | `/api/settings/years` | ADMIN, PRINCIPAL, TEACHER, ACCOUNTANT |  |
| POST | `/api/settings/years` | ADMIN | `AcademicYearForm` |
| PUT | `/api/settings/years/{id}` | ADMIN | `AcademicYearForm` |
| POST | `/api/settings/years/{id}/current` | ADMIN |  |
| GET | `/api/audit` | ADMIN | ?q, page, size |

### Images

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/branding` | Anybody |  |
| GET | `/api/media/slots` | ADMIN |  |
| GET | `/api/media` | ADMIN | ?slot |
| POST | `/api/media` | ADMIN | ?slot |
| PATCH | `/api/media/{id}` | ADMIN | `MediaUpdateRequest` |
| DELETE | `/api/media/{id}` | ADMIN |  |
| PUT | `/api/branding/rotation` | ADMIN | `RotationRequest` |
| POST | `/api/students/{id}/photo` | ADMIN, PRINCIPAL |  |
| DELETE | `/api/students/{id}/photo` | ADMIN, PRINCIPAL |  |

### Email

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/email/stats` | ADMIN |  |
| GET | `/api/email/notifications` | ADMIN | ?status |
| GET | `/api/email/notifications/{id}` | ADMIN |  |
| POST | `/api/email/notifications/{id}/retry` | ADMIN |  |
| POST | `/api/email/notifications/{id}/cancel` | ADMIN |  |
| POST | `/api/email/retry-failed` | ADMIN |  |
| POST | `/api/email/send` | ADMIN | `SimpleEmailRequest` |
| POST | `/api/email/test` | ADMIN | `TestEmailRequest` |
| GET | `/api/email/settings` | ADMIN |  |
| PUT | `/api/email/settings` | ADMIN | `SettingsRequest` |
| GET | `/api/email/templates` | ADMIN |  |
| PUT | `/api/email/templates/{key}` | ADMIN |  |
| DELETE | `/api/email/templates/{key}` | ADMIN |  |
| POST | `/api/email/fee-reminders` | ADMIN, ACCOUNTANT | ?classId |

### Subscription

| Method | Path | Who | Body and parameters |
|---|---|---|---|
| GET | `/api/subscription` | ADMIN |  |
| POST | `/api/subscription/activate` | ADMIN | `ActivateRequest` |
| POST | `/api/vendor/licenses` | Anybody |  |
