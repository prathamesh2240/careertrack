# CareerTrack REST API Reference

Base URL: `http://localhost:8080/api`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

All protected endpoints require the HTTP header:
```
Authorization: Bearer <jwt_access_token>
```

## Standard Response Envelope

```json
{
  "success": true,
  "message": "Success",
  "data": {},
  "timestamp": "2026-12-08T17:00:00Z"
}
```

---

## 1. Authentication

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | Public | Register a new user and return JWT |
| POST | `/api/auth/login` | Public | Authenticate user and return JWT |

### Register Request
```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "password": "Password123"
}
```

---

## 2. Dashboard Analytics

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/dashboard/stats` | JWT | Overview metrics, recent apps, upcoming interviews |
| GET | `/api/dashboard/monthly-activity` | JWT | Last 6 months applications, interviews, offers |
| GET | `/api/dashboard/status-distribution` | JWT | Application counts and percentages by status |

---

## 3. Job Applications

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/applications` | JWT | Create a new job application |
| GET | `/api/applications` | JWT | List paginated applications (`status`, `search`, `page`, `size`, `sortBy`, `sortDir`) |
| GET | `/api/applications/{id}` | JWT | Get single application details |
| PUT | `/api/applications/{id}` | JWT | Update an application |
| DELETE | `/api/applications/{id}` | JWT | Delete an application (cascades linked interviews) |

**Allowed `status` values:** `SAVED`, `APPLIED`, `ASSESSMENT`, `INTERVIEW`, `SELECTED`, `REJECTED`, `WITHDRAWN`  
**Allowed `jobType` values:** `REMOTE`, `HYBRID`, `ONSITE`  
**Allowed `employmentType` values:** `FULL_TIME`, `INTERNSHIP`, `CONTRACT`, `PART_TIME`

---

## 4. Interviews

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/interviews` | JWT | Schedule a new interview for an owned application |
| GET | `/api/interviews` | JWT | List interviews (`applicationId`, `result`, `search`, `page`, `size`, `sortBy`, `sortDir`) |
| GET | `/api/interviews/{id}` | JWT | Get single interview |
| PUT | `/api/interviews/{id}` | JWT | Update interview schedule, notes, feedback, or result |
| DELETE | `/api/interviews/{id}` | JWT | Delete an interview |

**Allowed `interviewType` values:** `VIDEO`, `PHONE`, `ONSITE`, `TECHNICAL`, `HR`, `SYSTEM_DESIGN`, `ASSESSMENT`  
**Allowed `result` values:** `PENDING`, `PASSED`, `FAILED`, `CANCELLED`, `RESCHEDULED`

---

## 5. Companies

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/companies` | JWT | Create a company record |
| GET | `/api/companies` | JWT | List paginated companies (`search`, `page`, `size`, `sortBy`, `sortDir`) |
| GET | `/api/companies/all` | JWT | Unpaginated company list for dropdowns |
| GET | `/api/companies/{id}` | JWT | Get company details |
| PUT | `/api/companies/{id}` | JWT | Update company details |
| DELETE | `/api/companies/{id}` | JWT | Delete company (detaches from applications without deleting them) |

---

## 6. Profile

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/profile` | JWT | Fetch current user's profile and technical skills |
| PUT | `/api/profile` | JWT | Update profile details and skills list |

---

## 7. Job Description Skill Analyzer

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/analyzer/analyze` | JWT | Extract skills from JD text and compare against user profile skills |
