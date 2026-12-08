# CareerTrack — Smart Job Application & Interview Management Platform

CareerTrack is a full-stack SaaS web application built with **Java 17, Spring Boot 3, Spring Security (JWT), PostgreSQL, Flyway, React, Vite, and Tailwind CSS**. It centralizes job applications, interview scheduling, company research, placement analytics, and keyword-based job description skill matching in one clean dashboard.

---

## Key Features

- **Authentication & User Isolation:** Registration, login, BCrypt password hashing, stateless JWT Bearer authentication, protected frontend routes, and strict user-level data isolation across all APIs.
- **Analytics Dashboard:** Real-time database-backed KPIs (total applications, in-progress, scheduled interviews, offers, rejections, success rate), 6-month activity bar chart, application status pie chart, recent applications, and upcoming interviews.
- **Job Application Tracker:** Full CRUD, search by company/role/location, status filtering (`SAVED`, `APPLIED`, `ASSESSMENT`, `INTERVIEW`, `SELECTED`, `REJECTED`, `WITHDRAWN`), sorting, and server-side pagination.
- **Interview Management:** Schedule and track interview rounds, interview types, meeting URLs/locations, preparation notes, feedback, and results (`PENDING`, `PASSED`, `FAILED`, `RESCHEDULED`, `CANCELLED`).
- **Company Directory:** Store target companies, websites, industries, locations, HR contact information, and notes; link companies directly to job applications.
- **Profile & Skills Management:** Manage contact details, education, target job role, portfolio links, and technical skill tags.
- **JD Skill Match Analyzer:** Extracts technical skills from job descriptions using a curated engineering skill dictionary and compares them against saved profile skills to highlight matched and missing skills.

---

## Technology Stack

| Layer | Technologies |
|-------|-------------|
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Hibernate, Spring Security, JJWT 0.12.6, Bean Validation, Lombok, Maven |
| **Database** | PostgreSQL, Flyway Migrations, H2 (Test Profile) |
| **Frontend** | React 18, Vite, Tailwind CSS, Axios, React Router v6, Recharts, Lucide React |
| **API Docs & Testing** | Springdoc OpenAPI / Swagger UI, JUnit 5, Mockito, Spring MockMvc |
| **Deployment** | Vercel (Frontend), Render + Docker (Backend), Neon PostgreSQL (Database) |

---

## Architecture

```
+-----------------------+       HTTPS / JSON (JWT)       +-----------------------------------+
|  React + Vite Client  | -----------------------------> |   Spring Boot 3 REST API          |
|  (Vercel)             |                                |   (Render / Docker)               |
|                       | <----------------------------- |                                   |
|  - Axios Interceptors |                                |  Controller -> Service -> Repo    |
|  - Recharts Analytics |                                |  Spring Security + JWT Filter     |
|  - Tailwind SaaS UI   |                                |  GlobalExceptionHandler + DTOs    |
+-----------------------+                                +-----------------------------------+
                                                                           |
                                                                 JPA / Hibernate + Flyway
                                                                           |
                                                                           v
                                                         +-----------------------------------+
                                                         |   PostgreSQL Database             |
                                                         |   (Local / Neon PostgreSQL)       |
                                                         +-----------------------------------+
```

---

## Database Schema

Normalized PostgreSQL schema managed by Flyway (`backend/src/main/resources/db/migration/V1__init_schema.sql`):

- `users` (`id`, `full_name`, `email`, `password_hash`, `created_at`, `updated_at`)
- `user_profiles` (`id`, `user_id` FK UNIQUE, `phone_number`, `education`, `technical_skills`, `target_job_role`, `bio`, `linkedin_url`, `github_url`, `portfolio_url`, `created_at`, `updated_at`)
- `companies` (`id`, `user_id` FK, `name`, `website`, `industry`, `location`, `hr_contact_name`, `hr_contact_email`, `hr_contact_phone`, `notes`, `created_at`, `updated_at`)
- `job_applications` (`id`, `user_id` FK, `company_id` FK nullable, `company_name`, `job_title`, `job_description`, `job_location`, `job_type`, `employment_type`, `salary_range`, `job_url`, `applied_date`, `application_deadline`, `status`, `notes`, `created_at`, `updated_at`)
- `interviews` (`id`, `user_id` FK, `job_application_id` FK, `interview_date_time`, `interview_round`, `interview_type`, `location_or_url`, `preparation_notes`, `feedback`, `result`, `created_at`, `updated_at`)

---

## API Endpoints

See [docs/API.md](docs/API.md) for detailed request/response schemas and [Swagger UI](http://localhost:8080/swagger-ui.html) when running locally.

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`
- **Dashboard:** `GET /api/dashboard/stats`, `GET /api/dashboard/monthly-activity`, `GET /api/dashboard/status-distribution`
- **Applications:** `POST /api/applications`, `GET /api/applications`, `GET /api/applications/{id}`, `PUT /api/applications/{id}`, `DELETE /api/applications/{id}`
- **Interviews:** `POST /api/interviews`, `GET /api/interviews`, `GET /api/interviews/{id}`, `PUT /api/interviews/{id}`, `DELETE /api/interviews/{id}`
- **Companies:** `POST /api/companies`, `GET /api/companies`, `GET /api/companies/all`, `GET /api/companies/{id}`, `PUT /api/companies/{id}`, `DELETE /api/companies/{id}`
- **Profile:** `GET /api/profile`, `PUT /api/profile`
- **JD Analyzer:** `POST /api/analyzer/analyze`

---

## Local Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 18+ and npm
- PostgreSQL 15+ (or Docker)

### 1. Start PostgreSQL
Create a database named `careertrack` in local PostgreSQL (or start Postgres via Docker, which creates it automatically):
```bash
psql -U postgres -c "CREATE DATABASE careertrack;"
# OR with Docker:
docker compose up -d postgres
```

### 2. Configure & Run Backend
```bash
cd backend
cp .env.example .env
mvn spring-boot:run
```
Backend starts on `http://localhost:8080`. Flyway automatically creates tables and `DemoDataSeeder` creates a demo account (`demo@careertrack.dev` / `Demo@1234`) when `SEED_DEMO_DATA=true`.

### 3. Configure & Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend starts on `http://localhost:5173` and proxies `/api` to `http://localhost:8080`.

### 4. Run Backend Tests
```bash
cd backend
mvn test
```

---

## Environment Variables

### Backend (`backend/.env.example`)
| Variable | Description | Example |
|----------|-------------|---------|
| `PORT` | Server port | `8080` |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `prod` |
| `DATABASE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://<neon-host>/careertrack?sslmode=require` |
| `DATABASE_USERNAME` | Database username | `postgres` |
| `DATABASE_PASSWORD` | Database password | `***` |
| `JWT_SECRET` | Base64-encoded 256-bit+ HMAC secret | `...` |
| `JWT_EXPIRATION_MS` | Token TTL in ms | `86400000` |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins | `https://your-app.vercel.app` |
| `SEED_DEMO_DATA` | Seed demo account on boot | `true` |

### Frontend (`frontend/.env.example`)
| Variable | Description | Example |
|----------|-------------|---------|
| `VITE_API_BASE_URL` | Backend API base URL | `https://careertrack-api.onrender.com/api` |

---

## Deployment Guide

1. **Database (Neon PostgreSQL):** Create a free Neon project, copy the JDBC connection string (`jdbc:postgresql://<host>/<db>?sslmode=require`), username, and password.
2. **Backend (Render):** Connect this repository to Render using `render.yaml` (Docker runtime, root directory `backend`). Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS`.
3. **Frontend (Vercel):** Import the repository in Vercel with Root Directory `frontend`, build command `npm run build`, output directory `dist`, and environment variable `VITE_API_BASE_URL` pointing to your Render backend URL + `/api`. `frontend/vercel.json` handles React Router SPA rewrites.

---

## Resume-Ready Project Summary

> **CareerTrack — Full-Stack Job Application & Interview Management Platform** *(Java 17, Spring Boot 3, Spring Security, JWT, PostgreSQL, Flyway, React, Tailwind CSS)*
> - Architected a multi-user RESTful backend in Spring Boot following a layered Controller-Service-Repository-DTO architecture with Flyway-managed PostgreSQL migrations and user-isolated data access.
> - Implemented stateless JWT authentication and BCrypt password hashing using Spring Security, along with global validation, exception handling, server-side pagination, and OpenAPI/Swagger documentation.
> - Built a responsive React + Tailwind CSS dashboard featuring live database-backed analytics charts (Recharts), application pipeline management, interview scheduling, company tracking, and a keyword-based job description skill-match analyzer.
> - Verified core security, data isolation, and business logic with JUnit 5, Mockito, and Spring MockMvc integration tests, and containerized the backend with Docker for deployment on Render, Vercel, and Neon PostgreSQL.

---

## Screenshots & Live Links

- **Frontend URL:** *(Add Vercel deployment URL after deploying)*
- **Backend Swagger UI:** *(Add Render URL + `/swagger-ui.html` after deploying)*
- **Screenshots:** *(Add dashboard, applications table, and interview tracker screenshots in `docs/screenshots/`)*
