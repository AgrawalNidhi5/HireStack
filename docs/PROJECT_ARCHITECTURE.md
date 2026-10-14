# HireStack — Technical Architecture Document

## 1. System Overview

**HireStack** is a modern full-stack campus recruitment and job portal application built using **Java 17**, **Spring Boot 4.1.1**, **Spring Security**, **JJWT (Java JWT 0.12.6)**, **Spring Data JPA / Hibernate ORM**, **MySQL 8.0**, and a responsive **React 19 + TypeScript + Tailwind CSS** frontend.

The application serves two distinct user personas:
1. **Students / Job Seekers (`ROLE_STUDENT`)**: Can register, authenticate, discover job openings with keyword/location/type filtering, submit applications, view application tracking statuses, and track live stats on a dedicated dashboard.
2. **Recruiters / Employers (`ROLE_RECRUITER`)**: Can register, authenticate, create new job requisitions, view/edit/toggle/delete their own job listings, view applicants for their jobs, and update candidate progression through a controlled status pipeline (`APPLIED` → `SHORTLISTED` → `INTERVIEW` → `SELECTED` / `REJECTED`).

---

## 2. High-Level Architecture Diagram

```mermaid
graph TD
    Client["Client Browser (React 19 + TypeScript + Tailwind CSS)"]
    
    subgraph SpringBootBackend["Spring Boot Monolith Backend (Port 8080)"]
        Filter["JwtAuthenticationFilter (OncePerRequestFilter)"]
        SecFilterChain["Spring Security Filter Chain (Stateless JWT)"]
        
        subgraph Controllers["REST Controllers Layer"]
            AuthController["AuthController (/api/auth)"]
            JobController["JobController (/api/jobs)"]
            AppController["ApplicationController (/api/applications)"]
            StudentController["StudentController (/api/student)"]
            RecruiterController["RecruiterController (/api/recruiter)"]
            AdminController["AdminController (/api/admin)"]
        end

        subgraph ExceptionHandling["Global Exception Handling"]
            GlobalHandler["GlobalExceptionHandler (@RestControllerAdvice)"]
        end

        subgraph Services["Service Layer (Business Logic & Transactions)"]
            AuthService["AuthService"]
            JobService["JobService"]
            ApplicationService["ApplicationService"]
            CustomUserDetailsService["CustomUserDetailsService"]
            JwtService["JwtService (HMAC-SHA256)"]
        end

        subgraph Repositories["Data Access Layer (Spring Data JPA)"]
            UserRepo["UserRepository"]
            JobRepo["JobRepository"]
            AppRepo["ApplicationRepository"]
        end
    end

    subgraph Database["Relational Database (MySQL 8.0)"]
        UsersTable[("users")]
        JobsTable[("jobs")]
        AppsTable[("applications (Unique: student_id, job_id)")]
    end

    Client -->|HTTP / REST JSON| Filter
    Filter --> SecFilterChain
    SecFilterChain --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> Database
    Controllers -.->|Catches Exceptions| GlobalHandler
    GlobalHandler -.->|Standardized ErrorResponse| Client
```

---

## 3. Layered Design and Separation of Concerns

1. **Presentation Layer (Frontend)**:
   - React 19 single page application bundled with Vite.
   - Centralized authentication context (`AuthContext`) managing JWT persistence in `localStorage`.
   - Automatic HTTP request interceptor appending `Authorization: Bearer <token>`.
   - Role-based route guard (`ProtectedRoute`) enforcing access control before rendering UI.

2. **API / Controller Layer**:
   - Accepts incoming HTTP requests, maps JSON bodies using Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Size`).
   - Delegates business operations strictly to the service layer.
   - Maps database entities to lightweight Data Transfer Objects (`JobResponse`, `ApplicationResponse`, `AuthResponse`) before returning responses.

3. **Business Logic & Service Layer**:
   - Encapsulates transaction boundaries (`@Transactional`).
   - Enforces domain rules:
     - Duplicate application prevention.
     - Role validation (e.g., students cannot post jobs, recruiters cannot apply).
     - Object ownership checks (recruiters can only edit/delete their own jobs and manage applications for their own jobs).
     - Job activity status validation (cannot apply to closed jobs).
     - Application status transition rules.

4. **Persistence & Data Access Layer**:
   - Spring Data JPA repositories extending `JpaRepository`.
   - Custom JPQL queries for search filtering (`searchJobs`) and pipeline aggregations.
   - Hibernate ORM mapping to MySQL relational schema.
   - Database-level integrity constraints (`uk_application_student_job`).

---

## 4. Security Architecture

- **Stateless Authentication**: Uses cryptographic JSON Web Tokens signed with HMAC-SHA256 (`Keys.hmacShaKeyFor`). The server does not maintain session state in memory.
- **Token Claims**: Subject contains user email; payload carries `role` claim. Expiration is set to 24 hours.
- **Authentication Filter**: `JwtAuthenticationFilter` intercepts requests, extracts the `Authorization: Bearer <token>` header, parses and verifies the token signature, loads `UserDetails` from MySQL, and populates the `SecurityContextHolder`.
- **Role Authority Prefix**: Roles stored as `STUDENT`, `RECRUITER`, `ADMIN` in MySQL are mapped to `ROLE_STUDENT`, `ROLE_RECRUITER`, `ROLE_ADMIN` by `User.withUsername(...).roles(...)`.
- **Protected Endpoints**:
  - `/api/auth/**`: Public (`permitAll`).
  - `GET /api/jobs/**`: Public (`permitAll`).
  - `/api/student/**`: `hasRole('STUDENT')`.
  - `/api/recruiter/**`: `hasRole('RECRUITER')`.
  - `/api/applications/**`: Authenticated (`authenticated()`).
  - Pre-flight `OPTIONS /**`, `/error`, and SPA static assets: `permitAll`.

---

## 5. Dual-Layer Duplicate Submission Prevention

To prevent a student from applying multiple times to the same job:

1. **Service-Layer Check (ApplicationService)**:
   ```java
   boolean alreadyApplied = applicationRepository.existsByStudentIdAndJobId(student.getId(), jobId);
   if (alreadyApplied) {
       throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied for this job");
   }
   ```
2. **Database-Level Unique Constraint (`applications` table)**:
   ```sql
   UNIQUE KEY `uk_application_student_job` (`student_id`, `job_id`)
   ```
3. **Concurrent Race Condition Handling**:
   If two parallel requests bypass the service-level check simultaneously, the database unique constraint aborts the second insert and throws `DataIntegrityViolationException`, which is caught and mapped to HTTP `409 Conflict`.
