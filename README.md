# Comp & Informatics Department Portal

**Kitale National Polytechnic — Computing and Informatics Department**

A full-featured departmental management portal built with Java 17, Spring Boot 4.1.1, PostgreSQL 19, Flyway, Spring Security, Thymeleaf, and Bootstrap 5. Designed for the HOD (Admin), Lecturers, and Students of the Computing & Informatics Department.

---

## Features

### Authentication & Access Control
- Form-based login with BCrypt password hashing (strength 12)
- Self-registration for students with course/cohort selection
- Role-based authorization: `ROLE_ADMIN` (HOD), `ROLE_LECTURER`, `ROLE_STUDENT`
- Class Representative flag (`is_class_rep`) for privileged student actions
- Self-service `/profile` — update email, change password, toggle email notification alerts

### Role-Tailored Dashboards
- **Admin / HOD:** KPI cards (active students, lecturers, cohorts, open lab tickets) + direct shortcuts to all management panels
- **Lecturer:** Assigned units with Theory/Practical contact hours, personal weekly timetable, quick-post announcement, lab fault reporting
- **Student:** Enrolled TVET level & cohort badge, today's classes highlight, day-tabbed weekly timetable, recent announcements, quick links to study materials & PoE submissions

### TVET Program & Curriculum Management
- TVET Levels: Certificate III, Certificate IV, Diploma Level 5 & 6
- Manage courses with intake cohort codes (e.g., `DCS-24S`, `ICT-25J`)
- Curriculum units with Theory + Practical contact hours assigned to lecturers
- HOD admin panels: `/admin/courses`, `/admin/units`, `/admin/users`

### Timetable Manager (with Conflict Detection)
- Full CRUD UI at `/timetables/manage` (Admin + Lecturer)
- Server-side overlap validation: blocks double-booking the **same venue**, **same lecturer**, or **same course cohort** on the same `dayOfWeek` when time ranges overlap
- Standardized computer lab venues: Software Lab 1 & 2, Hardware & Networking Lab, Cisco Lab, Lecture Hall A

### Study Materials & Past Papers Repository
- Upload Lecture Notes, Lab Manuals, KNEC Past Papers, CDACC Assessment Guides
- Scoped by course and unit; restricted upload/delete to Admin + Lecturer
- Safe local file storage (externalized `${UPLOAD_DIR:uploads}`), max 20 MB, restricted to `.pdf`, `.docx`, `.pptx`, `.zip`
- Role/course-scoped download endpoint

### CDACC Portfolio of Evidence (PoE)
- Lecturers create practical tasks per unit with optional due dates
- Students upload evidence files (one submission per task, re-upload replaces the previous)
- Lecturer grading: `PENDING` → `COMPETENT` / `NOT_YET_COMPETENT` with remarks
- Student view shows competency status and lecturer feedback

### Computer Lab Issue Tracker
- Log hardware/software issues per lab venue with status `OPEN` → `IN_PROGRESS` → `RESOLVED`
- Class Reps, Lecturers, and Admins can report issues; HOD/technicians track lab readiness

### Student Notification & Departmental Messaging System
- **In-App Bell Notification Center:** Live unread badge in the navbar; top-5 recent dropdown; full `/notifications` page with filter tabs (All, Unread, Timetables, Results, Department Info)
- **Asynchronous Email Alerts:** `@Async @EventListener` dispatches HTML/plain-text emails for recipients with email alerts enabled — SMTP failures never roll back database transactions
- **Automatic Triggers:**
  - Timetable published/updated → notifies enrolled cohort students
  - Practical results released → notifies the individual student (grade not exposed in notification body)
  - Announcements posted → notifies global or course-scoped students
  - Study material uploaded → notifies enrolled cohort students
- **Departmental Messaging** (`/messages/compose`, Admin + Lecturer): send a direct message to all department students (HOD only), a specific TVET cohort, or an individual student by admission number
- IDOR protection: students can only mark their **own** notifications as read (ownership checked in service layer)
- Per-user **email alert toggle** in `/profile` (in-app bell always active)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.1 |
| Security | Spring Security 6 (BCrypt, form login) |
| Persistence | Spring Data JPA / Hibernate (`ddl-auto=validate`) |
| Database | PostgreSQL 19 |
| Schema Migrations | Flyway (V1 → V6) |
| Templating | Thymeleaf 3 + `thymeleaf-extras-springsecurity6` |
| Frontend | Bootstrap 5.3, Google Fonts (Montserrat), inline 24×24 SVG icons |
| Email | JavaMailSender (Mailtrap sandbox in dev) |
| File Storage | Local filesystem (externalized path) |
| Build | Maven 3.9 (Maven Wrapper) |
| Containerization | Docker (multi-stage — `maven:3.9.9-eclipse-temurin-17` + `eclipse-temurin:17-jre-alpine`) |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/department/portal/
│   │   ├── config/            # SecurityConfig, DataInitializer
│   │   ├── controller/        # Web MVC + REST controllers, GlobalNotificationAdvice
│   │   ├── event/             # DepartmentNotificationEvent
│   │   ├── model/             # JPA entities and enums
│   │   ├── repository/        # Spring Data JPA repositories
│   │   └── service/           # Business logic, NotificationEventListener
│   └── resources/
│       ├── db/migration/      # Flyway V1–V6 SQL migrations
│       ├── templates/         # Thymeleaf HTML (fragments/layout.html, fragments/icons.html)
│       └── application.properties
└── test/
    └── java/                  # Unit tests (TimetableService conflict detection, IDOR guard)
```

---

## Database Migrations (Flyway)

| Version | Description |
|---|---|
| `V1` | Initial schema: `users`, `courses`, `units`, `timetables`, `announcements` |
| `V2` | Seed data (admin user, sample courses) |
| `V3` | TVET Phase 1: `tvet_level`, `intake_cohort`, `theory_hours`, `practical_hours`, `is_enabled` |
| `V4` | Timetable labs & study materials: `lab_venues`, `study_materials` |
| `V5` | PoE & lab tickets: `is_class_rep` on users, `practical_tasks`, `practical_submissions`, `lab_tickets` |
| `V6` | Notification center: `notifications` table, `notify_email` on users |

---

## Running Locally

### Prerequisites
- JDK 17+ (JDK 27 works — Lombok has been replaced with explicit Java accessors)
- PostgreSQL running on `localhost:5432`
- Maven (or use the included Maven Wrapper)

### 1. Create the database
```sql
CREATE DATABASE comp_info_dept_portal;
```

### 2. Set environment variables (or use `application-local.properties`)

Create `src/main/resources/application-local.properties` (gitignored):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/comp_info_dept_portal
spring.datasource.username=postgres
spring.datasource.password=YOUR_LOCAL_PASSWORD
```

### 3. Run
```bash
./mvnw spring-boot:run
```

Flyway automatically applies all migrations (`V1`–`V6`) on startup. The app starts on `http://localhost:8080`.

### 4. Default Admin Login
| Username | Password |
|---|---|
| `admin` | `admin123` |

---

## Deploying to Render

The project includes a `Dockerfile` and `.dockerignore` for Docker-based deployment.

### Environment Variables (set in Render Web Service → Environment)

| Variable | Description |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:5432/comp_info_dept_portal` |
| `DB_USERNAME` | Render PostgreSQL username |
| `DB_PASSWORD` | Render PostgreSQL password |
| `MAIL_HOST` | SMTP host (default: `sandbox.smtp.mailtrap.io`) |
| `MAIL_PORT` | SMTP port (default: `587`) |
| `MAILTRAP_USER` | SMTP username |
| `MAILTRAP_PASS` | SMTP password |
| `UPLOAD_DIR` | File upload directory path (default: `uploads`) |

> **PORT** is injected automatically by Render and bound via `server.port=${PORT:8080}`.

Flyway runs all migrations automatically on first startup against the Render-managed PostgreSQL instance.

---

## Security Notes

- Credentials are **never** hardcoded — all sensitive values use `${ENV_VAR:default}` in `application.properties`
- `application-local.properties` (which holds local DB credentials) is listed in `.gitignore` and is **never committed**
- IDOR protection: each student can only read and mark their **own** notifications
- `/messages/compose` restricted to `ROLE_ADMIN` and `ROLE_LECTURER`
- Uploaded files are restricted to `.pdf`, `.docx`, `.pptx`, `.zip` with a 20 MB size cap

---

## Default Colour Theme

| Token | Value |
|---|---|
| Primary (Maroon) | `#A04856` |
| Primary Hover | `#833542` |
| Primary Background | `#FDF2F4` |
| Page Background | `#F3F4F8` |
| Card / Surface | `#FFFFFF` |
| Text Primary | `#1E293B` |
| Text Secondary | `#475569` |
| Border | `#E2E8F0` |
