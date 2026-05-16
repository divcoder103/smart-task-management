# Smart Task Management System

A production-ready REST API for task management built with **Spring Boot**, featuring JWT-based authentication, Role-Based Access Control (RBAC), and full CRUD operations.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2, Spring MVC, Spring Security |
| Database | PostgreSQL + Spring Data JPA / Hibernate |
| Auth | JWT (stateless, RBAC — ADMIN / USER) |
| Testing | JUnit 5, Mockito |
| Docs | Swagger / OpenAPI 3 |
| Build | Maven |

## Features

- JWT authentication (register, login, stateless sessions)
- Role-based access control — `ROLE_USER` and `ROLE_ADMIN`
- Full task CRUD: create, read, update, delete
- Filter tasks by status (`TODO`, `IN_PROGRESS`, `DONE`)
- Task priority levels: `LOW`, `MEDIUM`, `HIGH`
- Global exception handling with structured error responses
- SLF4J logging across all service layers
- Swagger UI for interactive API documentation
- Unit tests with JUnit 5 + Mockito

## Getting Started

### Prerequisites
- Java 17+
- PostgreSQL running locally
- Maven 3.8+

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/smart-task-management.git
   cd smart-task-management
   ```

2. **Create the database**
   ```sql
   CREATE DATABASE taskmanager;
   ```

3. **Update credentials** in `src/main/resources/application.properties`
   ```properties
   spring.datasource.username=postgres
   spring.datasource.password=your_password
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access Swagger UI**
   ```
   http://localhost:8080/swagger-ui.html
   ```

## API Endpoints

### Auth
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login, returns JWT | Public |

### Tasks
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/tasks` | Create a task | USER |
| GET | `/api/tasks` | Get my tasks (optional `?status=TODO`) | USER |
| GET | `/api/tasks/{id}` | Get task by ID | USER |
| PUT | `/api/tasks/{id}` | Update task | USER |
| DELETE | `/api/tasks/{id}` | Delete task | USER |

### Admin
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/tasks` | Get all tasks (all users) | ADMIN |

## Example Request

**Register:**
```json
POST /api/auth/register
{
  "username": "divyanshu",
  "email": "divyanshu@example.com",
  "password": "password123"
}
```

**Create Task** (with `Authorization: Bearer <token>`):
```json
POST /api/tasks
{
  "title": "Complete project report",
  "description": "Finish the Q2 report",
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2025-06-01T18:00:00"
}
```

## Running Tests
```bash
mvn test
```

## Author
**Divyanshu Singh** — [LinkedIn](https://linkedin.com) | [GitHub](https://github.com)
