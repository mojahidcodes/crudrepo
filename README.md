# Employee Management REST API

A production-ready Spring Boot 3.x REST API that provides full CRUD operations for managing employees, backed by an H2 file-based database and JPA persistence. The application follows a clean layered architecture (Controller → Service → Repository) and includes DTO mapping, Bean Validation, and a global exception handler (`@ControllerAdvice`).

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Setup & Run](#setup--run)
- [H2 Database Console](#h2-database-console)
- [REST API Endpoints](#rest-api-endpoints)
- [Example curl Commands](#example-curl-commands)
- [Validation Rules](#validation-rules)
- [Error Handling](#error-handling)
- [Running Tests](#running-tests)
- [Notes](#notes)

---

## Overview

This service exposes a RESTful API for managing employee records. It supports:

- Creating, retrieving, updating, and deleting employees
- Listing employees with optional filtering by department
- Paginated list responses
- Request validation with meaningful error messages
- A health check endpoint for liveness/readiness probes
- An H2 web console for browsing data during development

---

## Tech Stack

- **Java:** 17
- **Framework:** Spring Boot 3.x
- **Build Tool:** Maven 3.8+
- **Persistence:** Spring Data JPA + Hibernate
- **Database:** H2 (file-based mode)
- **Validation:** Jakarta Bean Validation (Hibernate Validator)
- **Testing:** JUnit 5, Spring Boot Test, MockMvc
- **API:** REST (JSON)

---

## Prerequisites

Before running the application, make sure you have the following installed:

| Tool    | Version  | Verify with      |
| ------- | -------- | ---------------- |
| Java    | 17+      | `java -version`  |
| Maven   | 3.8+     | `mvn -version`   |
| curl    | any      | `curl --version` |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/employeeapi/
│   │   ├── EmployeeApiApplication.java
│   │   ├── controller/        # REST controllers (EmployeeController, HealthController)
│   │   ├── service/           # Business logic (EmployeeService)
│   │   ├── repository/        # Spring Data JPA repositories (EmployeeRepository)
│   │   ├── entity/            # JPA entities (Employee)
│   │   ├── dto/               # Request/response DTOs (EmployeeRequestDTO, EmployeeResponseDTO)
│   │   ├── mapper/            # DTO ↔ Entity mappers
│   │   ├── exception/        # Custom exceptions + GlobalExceptionHandler (@ControllerAdvice)
│   │   └── config/            # Application configuration
│   └── resources/
│       ├── application.yml    # App + H2 configuration
│       └── data/              # H2 file database is created here on first start
└── test/
    └── java/com/example/employeeapi/
        └── controller/        # MockMvc integration tests
```

---

## Setup & Run

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd employee-api
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The service starts on **http://localhost:8080**.

4. **Stop the application**
   Press `Ctrl + C` in the terminal.

> **Note:** On the very first start, the H2 file database is created automatically under the `./data` directory (e.g. `./data/employeedb.mv.db`). This directory is created on demand by Spring Boot — no manual setup is required.

---

## H2 Database Console

While the application is running, the H2 web console is available at:

- **URL:** http://localhost:8080/h2-console
- **Driver Class:** `org.h2.Driver`
- **JDBC URL:** `jdbc:h2:file:./data/employeedb`
- **User Name:** `sa`
- **Password:** *(leave empty)*

Click **Connect** to browse tables, run ad-hoc SQL, and inspect the `EMPLOYEES` table.

> The JDBC URL points to the file-based DB stored under `./data/employeedb.*`. Make sure the JDBC URL field matches exactly — it is the most common cause of "Database not found" errors.

---

## REST API Endpoints

Base path: `/api/employees`

| Method | Endpoint                              | Description                                |
| ------ | ------------------------------------- | ------------------------------------------ |
| POST   | `/api/employees`                      | Create a new employee                      |
| GET    | `/api/employees`                      | List employees (supports `department` + paging) |
| GET    | `/api/employees/{id}`                 | Get employee by ID                         |
| PUT    | `/api/employees/{id}`                 | Update an existing employee                |
| DELETE | `/api/employees/{id}`                 | Delete an employee                         |
| GET    | `/actuator/health`                    | Health check                               |

### Query Parameters for List

| Param         | Type   | Default | Description                                  |
| ------------- | ------ | ------- | -------------------------------------------- |
| `department`  | String | —       | Filter employees by exact department name    |
| `page`        | int    | `0`     | Zero-based page index                        |
| `size`        | int    | `20`    | Page size                                    |
| `sort`        | String | `id,asc`| Field and direction, e.g. `lastName,desc`    |

---

## Example curl Commands

> Replace `http://localhost:8080` if your server runs on a different host/port.

### 1. Health Check

```bash
curl -i http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### 2. Create an Employee

```bash
curl -i -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
        "firstName": "Jane",
        "lastName": "Doe",
        "email": "jane.doe@example.com",
        "department": "Engineering",
        "salary": 85000.00,
        "hireDate": "2024-01-15"
      }'
```

### 3. List All Employees

```bash
curl -i http://localhost:8080/api/employees
```

### 4. List Employees by Department (with pagination)

```bash
curl -i "http://localhost:8080/api/employees?department=Engineering&page=0&size=10&sort=lastName,asc"
```

### 5. Get Employee by ID

```bash
curl -i http://localhost:8080/api/employees/1
```

### 6. Update an Employee

```bash
curl -i -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
        "firstName": "Jane",
        "lastName": "Smith",
        "email": "jane.smith@example.com",
        "department": "Platform",
        "salary": 95000.00,
        "hireDate": "2024-01-15"
      }'
```

### 7. Delete an Employee

```bash
curl -i -X DELETE http://localhost:8080/api/employees/1
```

A successful delete returns HTTP `204 No Content`.

---

## Validation Rules

Request bodies are validated with Jakarta Bean Validation. Typical rules applied:

- `firstName`, `lastName` — `@NotBlank`, max 50 characters
- `email` — `@NotBlank`, `@Email`, must be unique
- `department` — `@NotBlank`, max 100 characters
- `salary` — `@NotNull`, `@PositiveOrZero`
- `hireDate` — `@NotNull`

Invalid payloads produce a `400 Bad Request` with a structured error body listing each field violation.

---

## Error Handling

All errors are handled centrally by a `@ControllerAdvice` (`GlobalExceptionHandler`) and return a consistent JSON envelope:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Employee with id 42 not found",
  "path": "/api/employees/42"
}
```

| Exception                    | HTTP Status |
| ---------------------------- | ----------- |
| `ResourceNotFoundException`  | 404         |
| `MethodArgumentNotValidException` (validation) | 400 |
| `DataIntegrityViolationException` (e.g. duplicate email) | 409 |
| `HttpMessageNotReadableException` | 400  |
| Any other unhandled exception | 500        |

---

## Running Tests

The project includes MockMvc-based integration tests for the controller layer.

```bash
mvn test
```

To run a single test class:

```bash
mvn test -Dtest=EmployeeControllerTest
```

---

## Notes

- The H2 file database is created automatically under `./data/` the first time the application starts. The directory and `employeedb.mv.db` file are generated on demand — no manual initialization is needed.
- To reset the database, stop the application and delete the contents of the `./data` directory, then start it again.
- The application uses the H2 file-based profile by default. Switching to another database (e.g. PostgreSQL, MySQL) is just a matter of updating the dependency and `application.yml`.
- Default server port is **8080**. Override with `--server.port=9090` if needed.

---

## License

This project is provided as a reference implementation. Adapt it freely for your own use.
