# Task & Project Management REST API
A simple Spring Boot REST API for managing projects, tasks, and team members.

## Tech Stack
- **Java 21** + **Spring Boot 3.2**
- **Spring Data JPA** (H2 in-memory database)
- **Spring Validation** (Bean Validation / JSR-380)
- **Lombok** (boilerplate reduction)
- **H2 Console** (live DB browser)

## Prerequisites
- Java 21+
- Maven 3.8+

## Run the Application

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080** and seeds demo data automatically.

Browse the live database: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: *(leave blank)*

---

## API Reference

### Members  `/api/members`

| Method | Endpoint          | Description        |
|--------|-------------------|--------------------|
| POST   | `/api/members`    | Create a member    |
| GET    | `/api/members`    | List all members   |
| GET    | `/api/members/{id}` | Get member by ID |
| PUT    | `/api/members/{id}` | Update member    |
| DELETE | `/api/members/{id}` | Delete member    |

**Create Member — Request Body:**
```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "role": "Developer"
}
```

---

### Projects  `/api/projects`

| Method | Endpoint               | Description                     |
|--------|------------------------|---------------------------------|
| POST   | `/api/projects`        | Create a project                |
| GET    | `/api/projects`        | List all (filter: `?status=`)   |
| GET    | `/api/projects/{id}`   | Get project with stats          |
| PUT    | `/api/projects/{id}`   | Update project                  |
| DELETE | `/api/projects/{id}`   | Delete project (cascades tasks) |

**Create Project — Request Body:**
```json
{
  "name": "Website Redesign",
  "description": "Full overhaul for Q2",
  "status": "ACTIVE",
  "deadline": "2025-06-30"
}
```

**Project Status values:** `ACTIVE` | `ON_HOLD` | `COMPLETED` | `CANCELLED`

**Project Response includes:**
```json
{
  "id": 1,
  "name": "Website Redesign",
  "status": "ACTIVE",
  "totalTasks": 4,
  "completedTasks": 1,
  "completionPercentage": 25
}
```

---

### Tasks  `/api/tasks`

| Method | Endpoint           | Description             |
|--------|--------------------|-------------------------|
| POST   | `/api/tasks`       | Create a task           |
| GET    | `/api/tasks`       | List/filter tasks       |
| GET    | `/api/tasks/{id}`  | Get task by ID          |
| PUT    | `/api/tasks/{id}`  | Update task             |
| DELETE | `/api/tasks/{id}`  | Delete task             |

**Filter Query Parameters:**
```
GET /api/tasks?projectId=1
GET /api/tasks?status=IN_PROGRESS
GET /api/tasks?priority=HIGH
GET /api/tasks?assigneeId=2
GET /api/tasks?projectId=1&status=TODO
GET /api/tasks?projectId=1&assigneeId=2
```

**Create Task — Request Body:**
```json
{
  "title": "Implement login page",
  "description": "Use JWT-based auth",
  "priority": "HIGH",
  "status": "TODO",
  "deadline": "2025-05-15",
  "projectId": 1,
  "assigneeId": 2
}
```

**Priority values:** `LOW` | `MEDIUM` | `HIGH` | `CRITICAL`

**Task Status values:** `TODO` | `IN_PROGRESS` | `IN_REVIEW` | `DONE` | `CANCELLED`

**Task Response includes `overdue` flag:**
```json
{
  "id": 3,
  "title": "Implement login page",
  "priority": "HIGH",
  "status": "IN_PROGRESS",
  "deadline": "2025-04-01",
  "overdue": true,
  "project": { "id": 1, "name": "Website Redesign", "status": "ACTIVE" },
  "assignee": { "id": 2, "name": "Alice Johnson", "email": "alice@example.com" }
}
```

---

## Validation Rules

| Field              | Rule                              |
|--------------------|-----------------------------------|
| Member name        | Required, not blank               |
| Member email       | Required, valid email, unique     |
| Project name       | Required, not blank               |
| Task title         | Required, not blank               |
| Task projectId     | Required                          |

**Validation error response:**
```json
{
  "status": 400,
  "error": "Validation Failed",
  "details": {
    "name": "Name is required",
    "email": "Must be a valid email address"
  }
}
```

---

## Business Logic

| Feature | Description |
|---------|-------------|
| **Completion %** | Auto-calculated on each project: `(DONE tasks / total tasks) * 100` |
| **Overdue flag** | Task is `overdue: true` if deadline < today and status is not DONE/CANCELLED |
| **Email uniqueness** | Duplicate email returns `400 Bad Request` |
| **Cascade delete** | Deleting a project automatically deletes all its tasks |
| **Flexible filtering** | Combine `projectId`, `status`, `priority`, `assigneeId` as query params |

---

## Database Schema

```
members
  id BIGINT PK
  name VARCHAR
  email VARCHAR UNIQUE
  role VARCHAR
  created_at TIMESTAMP

projects
  id BIGINT PK
  name VARCHAR
  description VARCHAR
  status VARCHAR        -- ACTIVE | ON_HOLD | COMPLETED | CANCELLED
  deadline DATE
  created_at TIMESTAMP
  updated_at TIMESTAMP

tasks
  id BIGINT PK
  title VARCHAR
  description VARCHAR
  priority VARCHAR      -- LOW | MEDIUM | HIGH | CRITICAL
  status VARCHAR        -- TODO | IN_PROGRESS | IN_REVIEW | DONE | CANCELLED
  deadline DATE
  project_id BIGINT FK -> projects.id
  assignee_id BIGINT FK -> members.id (nullable)
  created_at TIMESTAMP
  updated_at TIMESTAMP
```

---

## Run Tests

```bash
mvn test
```

15 integration tests cover CRUD operations, filtering, validation errors, and the completion percentage business logic.

---

## Quick Start with cURL

```bash
# 1. Create a team member
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","role":"Developer"}'

# 2. Create a project
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name":"My Project","deadline":"2025-12-31"}'

# 3. Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Build homepage","priority":"HIGH","projectId":1,"assigneeId":1,"deadline":"2025-06-01"}'

# 4. Mark task as done
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Build homepage","status":"DONE","projectId":1}'

# 5. Check project completion
curl http://localhost:8080/api/projects/1

# 6. Filter tasks
curl "http://localhost:8080/api/tasks?status=TODO&projectId=1"
curl "http://localhost:8080/api/tasks?priority=HIGH"
```
