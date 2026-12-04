
# HireStack — Campus Recruitment & Job Portal

A full-stack recruitment management platform that connects students, recruiters, and administrators through a secure, role-based digital hiring ecosystem.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![JUnit](https://img.shields.io/badge/Testing-JUnit_%26_Mockito-25A162?style=for-the-badge)

---

## Overview

HireStack simplifies the campus recruitment process by providing a centralized platform for job discovery, application management, candidate evaluation, and recruitment monitoring.

The application demonstrates practical software engineering concepts, including REST API development, stateless authentication, role-based authorization, relational database design, data integrity, exception handling, automated testing, and frontend-backend integration.

The React frontend and Spring Boot backend are integrated into a unified application that can be served through a single Spring Boot deployment.

---

## Table of Contents

- [Problem Statement](#problem-statement)
- [Key Features](#key-features)
- [Engineering Highlights](#engineering-highlights)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Database Design](#database-design)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Security Implementation](#security-implementation)
- [Getting Started](#getting-started)
- [Automated Testing](#automated-testing)
- [Engineering Challenges and Solutions](#engineering-challenges-and-solutions)
- [Future Enhancements](#future-enhancements)
- [Author](#author)

---

## Problem Statement

Traditional campus recruitment processes often involve fragmented communication, manual application tracking, and limited visibility into hiring progress.

Students may struggle to discover relevant opportunities, while recruiters must manage multiple applications and candidate statuses manually.

HireStack addresses these challenges through a centralized platform that enables:

- Efficient job discovery and application submission.
- Structured candidate and recruitment management.
- Transparent application status tracking.
- Secure access based on user responsibilities.
- Centralized administrative monitoring.

---

## Key Features

### Student Module

- Secure registration and authentication.
- Browse available job opportunities.
- Search and filter jobs by relevant criteria.
- Apply for active job openings.
- Track application progress.
- View personalized dashboard statistics.
- Access authenticated profile information.
- Prevention of duplicate job applications.

### Recruiter Module

- Secure recruiter authentication.
- Create and manage job postings.
- Update existing job information.
- Activate or deactivate job openings.
- View applicants for owned job postings.
- Manage candidate application statuses.
- Monitor recruitment activity through a dedicated dashboard.
- Ownership-based authorization for job management.

### Administrator Module

- Secure administrator authentication.
- Monitor platform-wide user statistics.
- View student and recruiter distribution.
- Monitor active and inactive job postings.
- Access centralized administrative dashboard.
- Restricted administrator account creation.

### Application Status Workflow

```mermaid
flowchart LR
    A[Applied] --> B[Shortlisted]
    B --> C[Interview]
    C --> D[Selected]
    B --> E[Rejected]
    C --> E
```

The diagram represents a typical recruitment workflow using the supported application statuses.

---

## Engineering Highlights

| Feature | Implementation |
|---|---|
| Authentication | Stateless JWT authentication |
| Authorization | Role-Based Access Control and resource ownership validation |
| Password Security | BCrypt password hashing |
| Data Integrity | Database-level unique constraints |
| Duplicate Prevention | Service-layer validation and database constraints |
| API Design | RESTful endpoints with appropriate HTTP status codes |
| Error Handling | Structured exception responses |
| Search | Dynamic filtering and server-side pagination |
| Configuration | Environment-based credential management |
| Testing | JUnit, Mockito and MockMvc |
| Deployment | Unified Spring Boot and React application |

---

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Core application development |
| Spring Boot | Application framework and configuration |
| Spring MVC | REST API development |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database access and persistence |
| Hibernate | Object-relational mapping |
| JWT | Token-based authentication |
| BCrypt | Secure password hashing |
| Maven | Dependency management and build automation |

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | Component-based user interface |
| TypeScript | Type-safe frontend development |
| Vite | Frontend development and build tooling |
| Tailwind CSS | Responsive interface styling |
| React Router | Client-side navigation |
| Lucide Icons | User interface icons |

### Database and Development Tools

| Technology | Purpose |
|---|---|
| MySQL 8.0 | Relational database |
| Swagger / OpenAPI | Interactive API documentation |
| JUnit 5 | Automated testing |
| Mockito | Dependency mocking |
| MockMvc | HTTP endpoint integration testing |
| Git | Version control |
| IntelliJ IDEA | Development environment |

---

## System Architecture

HireStack follows a layered architecture that separates presentation, security, business logic, and data persistence.

```mermaid
flowchart TD
    A["Client Browser"] --> B["React + TypeScript Frontend"]
    B -->|"HTTP / JSON"| C["Spring Boot REST APIs"]

    C --> D["Spring Security Filter Chain"]
    D --> E["JWT Authentication"]
    E --> F["Role-Based Authorization"]

    F --> G["Controller Layer"]
    G --> H["Service Layer"]
    H --> I["Repository Layer"]
    I --> J[("MySQL Database")]

    C --> K["Swagger / OpenAPI"]
```

### Architectural Layers

| Layer | Responsibility |
|---|---|
| Presentation Layer | User interface and interaction |
| Security Layer | JWT validation and authorization |
| Controller Layer | HTTP request and response handling |
| Service Layer | Business logic and validation |
| Repository Layer | Database operations |
| Persistence Layer | Data storage and relational integrity |

### Request Lifecycle

1. The user interacts with the React frontend.
2. The frontend sends an HTTP request to the backend.
3. Spring Security processes protected requests.
4. The JWT authentication filter validates the supplied token.
5. Authorization rules verify the user's permissions.
6. The controller delegates processing to the service layer.
7. The service executes business logic and accesses repositories.
8. The repository interacts with the MySQL database.
9. The backend returns a structured response to the frontend.

Public endpoints can be accessed without authentication.

---

## Database Design

HireStack uses a relational database model with three primary entities:

- User
- Job
- Application

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ JOBS : posts
    USERS ||--o{ APPLICATIONS : submits
    JOBS ||--o{ APPLICATIONS : receives

    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password
        VARCHAR role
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
        VARCHAR status
        DATETIME applied_at
    }
```

### Entity Relationships

- One recruiter can create multiple job postings.
- One student can submit multiple job applications.
- One job can receive applications from multiple students.
- Each application belongs to one student and one job.

### Database Constraints

- Unique email addresses prevent duplicate user registration.
- Foreign keys maintain relationships between entities.
- A compound unique constraint on `student_id` and `job_id` prevents duplicate applications.

Passwords are stored as BCrypt hashes rather than plaintext.

---

## Project Structure

```text
HireStack/
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   └── ...
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.ts
│
├── src/
│   ├── main/
│   │   ├── java/com/hirestack/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── HireStackApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       └── application.properties
│   │
│   └── test/java/com/hirestack/
│
├── docs/
│   └── PROJECT_ARCHITECTURE.md
│
├── .env.example
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

The directory tree highlights the main application modules.

Additional architectural documentation is available in [PROJECT_ARCHITECTURE.md](docs/PROJECT_ARCHITECTURE.md).

---

## API Documentation

HireStack exposes RESTful APIs for authentication, job management, application management, and dashboard operations.

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and obtain a JWT |

### Public Job APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/jobs` | Retrieve available jobs |
| GET | `/api/jobs?page=0&size=10` | Retrieve paginated jobs |

### Application APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/applications/jobs/{id}` | Submit a job application |
| GET | `/api/applications/my` | Retrieve student applications |
| PATCH | `/api/applications/{id}/status` | Update application status |

### Recruiter APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/recruiter/dashboard` | Retrieve recruiter statistics |
| POST | `/api/recruiter/jobs` | Create a job posting |
| PUT | `/api/recruiter/jobs/{id}` | Update an owned job |
| GET | `/api/recruiter/jobs/{id}/applicants` | Retrieve job applicants |

### User and Dashboard APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/profile` | Retrieve authenticated user profile |
| GET | `/api/student/dashboard` | Retrieve student statistics |

Administrator operations are protected under `/api/admin/**`.

### Interactive Swagger Documentation

After starting the application, access:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI specification: http://localhost:8080/v3/api-docs

For protected API requests, authenticate through the login endpoint and provide the returned JWT in the authorization header:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

### HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 OK | Successful request |
| 201 Created | Resource created successfully |
| 400 Bad Request | Invalid request or input |
| 401 Unauthorized | Missing or invalid authentication |
| 403 Forbidden | Insufficient permissions |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate resource or application |

---

## Security Implementation

Security is implemented across authentication, authorization, password storage, configuration, and resource access.

### JWT Authentication

HireStack uses stateless JSON Web Token authentication.

```mermaid
sequenceDiagram
    participant U as User
    participant F as React Frontend
    participant B as Spring Boot
    participant D as MySQL

    U->>F: Enter login credentials
    F->>B: POST /api/auth/login
    B->>D: Retrieve user
    D-->>B: User details and password hash
    B->>B: Validate BCrypt password
    B->>B: Generate JWT
    B-->>F: Return authentication response
    F->>B: Protected request with JWT
    B->>B: Validate token and permissions
    B-->>F: Authorized response
```

### Role-Based Access Control

| Role | Access Scope |
|---|---|
| STUDENT | Job discovery, applications and student dashboard |
| RECRUITER | Job management, applicant management and recruiter dashboard |
| ADMIN | Platform-wide administrative monitoring |

### Security Measures

- BCrypt password hashing.
- Stateless JWT authentication.
- Configurable token expiration.
- Role-based endpoint authorization.
- Recruiter resource ownership verification.
- Restricted public administrator registration.
- Environment-based database credentials.
- Environment-based JWT signing secret.
- Configurable initial administrator and recruiter passwords.
- Git exclusion of private environment files.
- No hardcoded login passwords in the frontend.

The login page provides email-only quick fill functionality for demo accounts.

The project is intended for local development and demonstration. Public production deployment would require additional infrastructure and security hardening.

---

## Getting Started

### Prerequisites

Ensure the following tools are installed:

- Java Development Kit 17 or compatible version.
- MySQL Server 8.0 or compatible version.
- Git.
- Node.js compatible with the project's Vite version.
- npm.

The included Maven wrapper can be used without installing Maven separately.

### 1. Clone the Repository

Clone this repository using the URL available under the GitHub Code button.

Navigate into the cloned project:

```powershell
cd HireStack
```

### 2. Create the Database

Open MySQL Workbench or the MySQL command-line client and execute:

```sql
CREATE DATABASE IF NOT EXISTS hirestack;
```

Ensure that your configured MySQL user has the necessary permissions for this database.

### 3. Configure Environment Variables

From the project root, create a private environment configuration file:

```powershell
Copy-Item .env.example .env.local
```

Open `.env.local` and configure the following variables:

```env
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_generated_jwt_secret
ADMIN_PASSWORD=your_secure_admin_password
RECRUITER_PASSWORD=your_secure_recruiter_password
```

Replace all placeholder values with your own credentials.

#### Generate a Secure JWT Secret

Run the following PowerShell commands:

```powershell
$bytes = New-Object byte[] 48
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Copy the generated value into `JWT_SECRET` in `.env.local`.

#### Load Environment Variables

Run the following commands in PowerShell:

```powershell
Get-Content .env.local | ForEach-Object {
    if ($_ -match '^\s*([^#=\s]+)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable(
            $matches[1], $matches[2], "Process"
        )
    }
}
```

Environment variables are loaded into the current terminal session. Repeat this step when opening a new terminal.

**Never commit `.env.local`, real passwords, or JWT signing secrets to version control.**

### 4. Run the Application

From the project root, in the same terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

The application will be available at:

http://localhost:8080

The repository includes compiled frontend assets, allowing the integrated application to run directly through Spring Boot.

### 5. Access Demo Accounts

| Role | Email | Password |
|---|---|---|
| Student | Register a new student account | User-defined password |
| Recruiter | recruiter@hirestack.com | Configured RECRUITER_PASSWORD |
| Administrator | admin@hirestack.com | Configured ADMIN_PASSWORD |

Administrator and recruiter accounts are initialized through the data seeder when they do not already exist.

Changing environment variables does not automatically reset the passwords of existing database accounts.

Sample job listings are demonstration data and do not represent verified employment opportunities.

### 6. Frontend Development

To work on the React frontend separately:

```powershell
cd frontend
npm ci
npm run dev
```

Use the local development URL displayed by Vite.

Ensure the Spring Boot backend is running when testing features that require API access.

### 7. Rebuild the Integrated Frontend

After making frontend changes, run:

```powershell
cd frontend
npm run build
cd ..
```

Copy the generated frontend build into Spring Boot's static resources:

```powershell
if (Test-Path .\src\main\resources\static\assets) {
    Remove-Item .\src\main\resources\static\assets -Recurse -Force
}

Copy-Item .\frontend\dist\* .\src\main\resources\static\ -Recurse -Force
```

Restart Spring Boot to serve the updated frontend.

---

## Automated Testing

HireStack includes a suite of 49 automated tests covering authentication, authorization, business logic, data integrity, and integration workflows.

### Test Coverage

| Test Class | Tests | Focus |
|---|---:|---|
| AuthServiceTest | 11 | Authentication and registration |
| JobServiceTest | 12 | Job management and authorization |
| ApplicationServiceTest | 13 | Application workflow and duplicate prevention |
| ApplicationDuplicateTest | 1 | Duplicate application integration testing |
| HireStackWorkflowIntegrationTest | 11 | End-to-end API workflows |
| HireStackApplicationTests | 1 | Application context loading |
| Total | 49 | Unit and integration tests |

### Important Test Scenarios

- Duplicate email registration.
- Invalid login credentials.
- Unauthorized administrator registration.
- Student access to recruiter endpoints.
- Recruiter access to student endpoints.
- Unauthenticated API requests.
- Duplicate job applications.
- Inactive job application rejection.
- Recruiter ownership violations.
- Application status updates.
- Invalid application status handling.
- Paginated job search.
- User profile retrieval.
- Dashboard statistics.

### Run Unit Tests

```powershell
.\mvnw.cmd test "-Dtest=AuthServiceTest,JobServiceTest,ApplicationServiceTest"
```

### Run the Complete Test Suite

Load the required environment variables and configure a dedicated disposable MySQL test database before running integration tests.

The integration tests create and modify database records. Do not run them against a production database or a database containing important user information.

Configure the test database URL for the current terminal:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/hirestack_test"
```

Create the `hirestack_test` database in MySQL before running:

```powershell
.\mvnw.cmd test
```

After testing, remove the temporary datasource override:

```powershell
Remove-Item Env:SPRING_DATASOURCE_URL
```

The latest test results can be reviewed in the generated Maven Surefire reports under `target/surefire-reports/`.

---

## Engineering Challenges and Solutions

### 1. Preventing Duplicate Applications

**Challenge:** A student may attempt to apply for the same job multiple times, including through concurrent requests.

**Solution:** HireStack implements two layers of protection:

- Service-layer validation checks whether the student has already applied.
- A compound database unique constraint prevents duplicate records even when concurrent requests bypass the initial check.

Duplicate application attempts are handled using HTTP 409 Conflict.

### 2. Preventing Unauthorized Resource Access

**Challenge:** A recruiter should not be able to modify another recruiter's job posting or access its applicants.

**Solution:** In addition to role-based authorization, the service layer validates resource ownership by comparing the authenticated recruiter with the recruiter associated with the requested job.

Unauthorized operations return HTTP 403 Forbidden.

### 3. Managing Authentication Without Server Sessions

**Challenge:** Maintaining server-side sessions introduces additional state management requirements.

**Solution:** HireStack uses stateless JWT authentication, allowing protected requests to be authenticated using signed tokens without maintaining traditional HTTP sessions.

### 4. Improving Job Search Efficiency

**Challenge:** Returning every job record in a single response becomes inefficient as the number of job postings increases.

**Solution:** Server-side pagination and dynamic filtering allow clients to request smaller, relevant subsets of job records.

### 5. Integrating Frontend and Backend Deployment

**Challenge:** Separate frontend and backend deployments introduce additional configuration and deployment complexity.

**Solution:** Compiled React assets are served through Spring Boot's static resource handling. Client-side routing is supported through SPA fallback configuration.

This allows HireStack to operate as a unified full-stack application.

### 6. Protecting Sensitive Configuration

**Challenge:** Hardcoded credentials create security risks when source code is shared publicly.

**Solution:** Database credentials, JWT signing secrets, and initial privileged account passwords are externalized through environment variables.

Private environment files are excluded from version control, while `.env.example` documents the required configuration.

---

## Future Enhancements

Potential improvements include:

- Resume upload and document management.
- Email notifications for application status updates.
- Interview scheduling.
- AI-assisted resume and job matching.
- Password reset and email verification.
- Refresh token and token revocation mechanisms.
- Recruitment analytics and reporting.
- Docker-based deployment.
- CI/CD automation using GitHub Actions.
- Cloud deployment and production monitoring.

These enhancements are planned possibilities and are not represented as currently implemented features.

---

## Author

**Nidhi Agrawal**

B.Tech in Computer Engineering

G H Raisoni College of Engineering and Management, Wagholi, Pune

### Areas of Interest

- Java Backend Development
- Full-Stack Development
- REST API Design
- Database Management
- Software Engineering
- Data Structures and Algorithms

---

## Acknowledgements

HireStack was developed as a hands-on software engineering project to explore secure backend development, modern frontend technologies, relational databases, and real-world recruitment workflows.

Built using Java, Spring Boot, React, TypeScript, and MySQL.

---

If you find this project useful, consider giving the repository a star.
