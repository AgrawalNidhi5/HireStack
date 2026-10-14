# HireStack — Enterprise Campus Recruitment & Job Portal Platform

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-Stateless_JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![React](https://img.shields.io/badge/React-19_SPA-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.0-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.4-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![OpenAPI / Swagger](https://img.shields.io/badge/Swagger_UI-OpenAPI_3.0-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](http://localhost:8080/swagger-ui.html)
[![JUnit 5 & Mockito](https://img.shields.io/badge/Tests-49%20Passed-brightgreen?style=for-the-badge&logo=junit5&logoColor=white)](https://junit.org/junit5/)

HireStack is a placement-ready, production-grade recruitment portal designed to connect students, recruiters, and platform administrators. Built with modern backend engineering principles, stateless JWT authentication, fine-grained Role-Based Access Control (RBAC), and dual-layer race-condition prevention, it provides a seamless, unified full-stack experience served directly from Spring Boot.

---

## 📑 Table of Contents
1. [Key Architectural Highlights](#-key-architectural-highlights)
2. [System Architecture](#-system-architecture)
3. [Technology Stack](#-technology-stack)
4. [Domain Model & Database Schema](#-domain-model--database-schema)
5. [Role-Based Access Control (RBAC)](#-role-based-access-control-rbac)
6. [Interactive API Documentation (Swagger / OpenAPI)](#-interactive-api-documentation-swagger--openapi)
7. [Getting Started & Installation](#-getting-started--installation)
8. [Automated Test Suite (49 Tests)](#-automated-test-suite-49-tests)
9. [Placement & Technical Interview Q&A](#-placement--technical-interview-qa)

---

## 🚀 Key Architectural Highlights

- **Stateless JWT Security Architecture:** Zero server-side session overhead (`SessionCreationPolicy.STATELESS`). Cryptographically signs HMAC-SHA256 tokens with configurable expiration.
- **Dual-Layer Duplicate Application Prevention:**
  - *Layer 1 (Application Service):* Fast in-memory JPA check (`existsByStudentIdAndJobId`) returning `409 Conflict`.
  - *Layer 2 (Database Constraint):* Compound unique constraint `uk_application_student_job (student_id, job_id)` catching concurrent multi-threaded race conditions.
- **Cross-Tenant Recruiter Ownership Defense:** Strict authorization checks verify that recruiters can only modify their own job openings and view candidates who applied to their postings (`403 Forbidden` on unauthorized tampering).
- **Public Admin Registration Prevention:** Public registration for the `ADMIN` role is blocked at the service level; platform administrators are seeded automatically on startup via `DataSeederConfig`.
- **Server-Side Pagination & Dynamic Filtering:** Backward-compatible paginated job search returning Spring Data `Page<JobResponse>` with multi-keyword, location, and employment type matching.
- **Unified Single-Jar Full-Stack Deployment:** Spring Boot embedded Tomcat serves both the RESTful APIs (`/api/**`), the OpenAPI Swagger UI (`/swagger-ui/**`), and the compiled React SPA directly with client-side fallback routing.

---

## 🏛 System Architecture

```mermaid
flowchart TD
    Client["Client Browser (React 19 + TypeScript SPA)"] -->|HTTP / JSON| Tomcat["Embedded Tomcat Server (Port 8080)"]
    Tomcat --> Routing{"Request Dispatcher"}

    Routing -->|"/api/auth/**, /api/jobs/**"| PublicEndpoints["Public Controller Layer"]
    Routing -->|"/api/student/**, /api/recruiter/**, /api/admin/**"| SecurityFilter["Spring Security Filter Chain\n(JwtAuthenticationFilter)"]
    Routing -->|"/swagger-ui/**, /v3/api-docs/**"| Swagger["Springdoc OpenAPI Engine"]
    Routing -->|"/* (Frontend SPA)"| SpaHandler["SpaWebMvcConfig\n(Classpath Static Resolver)"]

    SecurityFilter -->|Valid Bearer Token| Controllers["Protected REST Controllers\n(Job, Student, Recruiter, Admin)"]
    SecurityFilter -->|Missing / Invalid Token| Unauth["401 Unauthorized / 403 Forbidden"]

    Controllers --> Services["Business Logic Services\n(AuthService, JobService, ApplicationService)"]
    Services --> Repositories["Spring Data JPA Repositories"]
    Repositories --> Database[("MySQL 8.0 Database\n(hirestack)")]
```

---

## 🛠 Technology Stack

| Layer | Technology | Details |
|---|---|---|
| **Language** | Java 17 (OpenJDK) | Records, Text Blocks, Pattern Matching, Stream API |
| **Framework** | Spring Boot 4.1.1 | Spring MVC, Spring Data JPA, Spring Security |
| **Security** | Spring Security 6 + jjwt | Stateless Bearer Tokens, BCrypt password hashing |
| **Database** | MySQL 8.0 | InnoDB, Foreign Keys, Compound Unique Constraints |
| **ORM** | Hibernate 6 / JPA | Bidirectional lazy mapping, JPQL custom queries |
| **API Docs** | Springdoc OpenAPI 2.8.5 | Swagger UI 5, OpenAPI 3.0 schema generation |
| **Frontend** | React 19 + Vite 8 | TypeScript, Tailwind CSS, Lucide Icons |
| **Unit Testing** | JUnit 5 + Mockito | 36 isolated service mock unit tests |
| **Integration Testing**| Spring Boot Test + MockMvc | 13 dynamic end-to-end integration tests |

---

## 🗄 Domain Model & Database Schema

```mermaid
erDiagram
    USERS ||--o{ JOBS : "posts (as recruiter)"
    USERS ||--o{ APPLICATIONS : "submits (as student)"
    JOBS ||--o{ APPLICATIONS : "receives"

    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password "BCrypt Hash"
        VARCHAR role "STUDENT, RECRUITER, ADMIN"
        DATETIME created_at
    }

    JOBS {
        BIGINT id PK
        VARCHAR title
        VARCHAR company
        TEXT description
        VARCHAR location
        VARCHAR job_type
        VARCHAR skills
        VARCHAR salary
        BOOLEAN active
        BIGINT recruiter_id FK
        DATETIME created_at
    }

    APPLICATIONS {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT job_id FK
        VARCHAR status "APPLIED, SHORTLISTED, INTERVIEW, SELECTED, REJECTED"
        DATETIME applied_at
    }
```

### Unique Database Constraints
- `users.email` (Unique Index: `uk_user_email`)
- `applications (student_id, job_id)` (Compound Unique Index: `uk_application_student_job`)

---

## 👥 Role-Based Access Control (RBAC)

| Role | Permissions & Capabilities | Protected Routes |
|---|---|---|
| **STUDENT** | Explore & filter active jobs, submit job applications (single submission guarantee), track application status pipeline, view personal dashboard statistics. | `/api/student/**`, `/api/applications/jobs/{id}`, `/api/applications/my` |
| **RECRUITER** | Create new job openings, edit owned jobs, toggle job active/inactive, view applicants for posted jobs, update candidate status (`APPLIED` → `SHORTLISTED` → `INTERVIEW` → `SELECTED`). | `/api/recruiter/**`, `/api/applications/{id}/status` |
| **ADMIN** | System-wide platform observability, view total user distribution (Students, Recruiters, Admins), inspect all active/closed jobs across all companies. | `/api/admin/**` |

---

## 📖 Interactive API Documentation (Swagger / OpenAPI)

When the application is running, the interactive Swagger UI and OpenAPI documentation are available at:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI 3.0 Raw JSON Spec:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Authorizing in Swagger UI
Click the **Authorize 🔓** button in the top right of Swagger UI and enter your token as:
```text
Bearer <your_jwt_token_here>
```

---

## 💻 Getting Started & Installation

### Prerequisites
- Java Development Kit (JDK 17+)
- MySQL Server 8.0+
- Node.js 18+ & npm (for frontend development)
- Git

### 1. Database Configuration
Create the database in MySQL:
```sql
CREATE DATABASE hirestack;
```

### 2. Environment Setup
Create a `.env` file or export your database password:
```powershell
$env:DB_PASSWORD="your_mysql_password"
```

### 3. Run Application (Backend + Frontend)
Execute the Maven wrapper from the project root:
```powershell
.\mvnw.cmd spring-boot:run
```
Visit **`http://localhost:8080`** in your browser.

### 4. Default Demo Accounts
Use the one-click **Quick Fill** buttons on the Login page or use these credentials:

| Role | Email | Password | Dashboard URL |
|---|---|---|---|
| **Student** | `nidhi@test.com` | `REMOVED_DEMO_PASSWORD` | `/student/dashboard` |
| **Recruiter** | `recruiter@hirestack.com` | `REMOVED_DEMO_PASSWORD` | `/recruiter/dashboard` |
| **Administrator** | `admin@hirestack.com` | `REMOVED_ADMIN_PASSWORD` | `/admin/dashboard` |

---

## 🧪 Automated Test Suite (49 Tests)

Run the complete test suite with:
```powershell
.\mvnw.cmd test
```

### Test Breakdown
- **`AuthServiceTest` (11 Tests):** Registration validation, BCrypt password matching, JWT generation, duplicate email rejection (409), public admin block (403), invalid role rejection (400), login failures (401).
- **`JobServiceTest` (12 Tests):** Recruiter job creation, student post rejection (403), owner job updates, cross-recruiter modification rejection (403), active status toggles, job not found (404), filtered search.
- **`ApplicationServiceTest` (13 Tests):** Application submission, inactive job rejection (400), service-layer duplicate check (409), database race condition constraint handling (409), recruiter applicant listing, recruiter cross-ownership check (403), status progression.
- **`ApplicationDuplicateTest` (1 Test):** End-to-end multi-turn duplicate application submission returning HTTP 409 Conflict with standard error payload.
- **`HireStackWorkflowIntegrationTest` (11 Tests):** Full MockMvc integration testing covering Spring Security filter chain, RBAC route security, dashboard counters, and pagination metadata.
- **`HireStackApplicationTests` (1 Test):** Spring Boot context loading verification.

---

## 💡 Placement & Technical Interview Q&A

These are real technical interview questions you can answer using the HireStack codebase:

#### Q1: Why did you choose Stateless JWT authentication over traditional HttpSession cookies?
> **Answer:** In traditional session-based authentication, the server must keep a session state table in memory or a shared Redis store. As traffic scales horizontally across multiple server instances, sticky sessions or distributed session synchronization become necessary. With stateless JWTs, the token itself contains the user identity and granted authorities signed cryptographically with HMAC-SHA256. The server validates the signature in microseconds without any database lookup or server session storage, making HireStack horizontally scalable and cloud-native.

#### Q2: How did you handle concurrent duplicate job applications (Race Condition)?
> **Answer:** We implemented a **Dual-Layer Defense**:
> 1. In the application service layer, we check `applicationRepository.existsByStudentIdAndJobId(studentId, jobId)`. If true, we immediately throw a `409 Conflict`.
> 2. If two concurrent HTTP requests arrive simultaneously and both pass the initial read check before either commits, our database schema enforces a compound unique constraint: `@UniqueConstraint(name = "uk_application_student_job", columnNames = {"student_id", "job_id"})`. The second transaction fails with a `DataIntegrityViolationException`, which our service catches and safely translates into a clean `409 Conflict` response to the client.

#### Q3: How do you prevent Recruiter A from modifying or viewing applicants for Recruiter B's jobs?
> **Answer:** We enforce data ownership at the service layer in addition to URL role checks. When a recruiter updates a job (`/api/recruiter/jobs/{id}`) or requests applicants (`/api/recruiter/jobs/{id}/applicants`), the service extracts the authenticated recruiter's email from the security context, retrieves their database ID, and verifies `job.getRecruiter().getId().equals(currentRecruiter.getId())`. If the IDs do not match, a `ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to modify another recruiter's job")` is thrown.

#### Q4: How is the React Single Page Application served alongside REST APIs in a single JAR?
> **Answer:** In Vite, running `npm run build` generates production HTML, CSS, and JS bundles inside `src/main/resources/static/`. We implemented a custom `SpaWebMvcConfig` implementing `WebMvcConfigurer` with a `PathResourceResolver`. When an HTTP GET request arrives for a client-side route like `/student/dashboard` or `/login`, Spring Boot checks if the path starts with `/api/`, `/swagger-ui`, or `/v3/api-docs`. If not, it falls back to serving `index.html`, allowing React Router to manage client-side routing while keeping API endpoints strictly isolated.

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE).
