# Employee Task Management System

A clean Spring Boot REST API for managing departments, employees, and tasks. The project demonstrates Java 17, Spring Boot 3, REST API design, validation, exception handling, pagination, sorting, unit testing, and a maintainable layered architecture.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA + Hibernate
- MySQL
- Maven
- JUnit 5 + Mockito

## Domain Model

- `Department` has many `Employee` records.
- `Employee` belongs to one `Department`.
- `Employee` can have many `Task` records.
- `Task` can be assigned and filtered by status: `PENDING`, `IN_PROGRESS`, `COMPLETED`.

## API Highlights

- CRUD endpoints for departments, employees, and tasks
- Task assignment endpoint
- Employee pagination and sorting
- Task filtering by status
- Request validation with helpful field-level errors
- Centralized exception handling with consistent JSON responses

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/employeetaskmanagement/
│   │   ├── controller
│   │   ├── dto
│   │   ├── exception
│   │   ├── model
│   │   ├── repository
│   │   └── service
│   └── resources
└── test/
    └── java/com/example/employeetaskmanagement/
        ├── controller
        └── service
```

## Configuration

Update [src/main/resources/application.yml](/Users/abhishekjo/Documents/New project/src/main/resources/application.yml) with your local MySQL credentials before running the app.

Default database:

- URL: `jdbc:mysql://localhost:3306/employee_task_management`
- Username: `root`
- Password: `password`

## How To Run

1. Make sure MySQL is running.
2. Create or reuse a database named `employee_task_management`.
3. Run the app with Maven:

```bash
mvn spring-boot:run
```

## Main Endpoints

### Departments

- `POST /api/departments`
- `GET /api/departments`
- `GET /api/departments/{id}`
- `PUT /api/departments/{id}`
- `DELETE /api/departments/{id}`

### Employees

- `POST /api/employees`
- `GET /api/employees?page=0&size=10&sortBy=firstName&sortDir=asc`
- `GET /api/employees/{id}`
- `PUT /api/employees/{id}`
- `DELETE /api/employees/{id}`

### Tasks

- `POST /api/tasks`
- `GET /api/tasks`
- `GET /api/tasks?status=PENDING`
- `GET /api/tasks/{id}`
- `PUT /api/tasks/{id}`
- `PATCH /api/tasks/{id}/assign`
- `DELETE /api/tasks/{id}`

## Sample JSON Payloads

### Create Department

```json
{
  "name": "Engineering",
  "description": "Handles platform and product delivery"
}
```

### Create Employee

```json
{
  "firstName": "Ava",
  "lastName": "Patel",
  "email": "ava.patel@example.com",
  "jobTitle": "Backend Engineer",
  "departmentId": 1
}
```

### Create Task

```json
{
  "title": "Prepare sprint report",
  "description": "Summarize engineering progress and blockers",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2026-05-30",
  "employeeId": 1
}
```

### Assign Task

```json
{
  "employeeId": 1
}
```

## Testing

Run tests with:

```bash
mvn test
```

## Dev Seed Data

When the app runs with the `dev` profile, it automatically loads sample departments, employees, and tasks into the in-memory H2 database. This makes the API demo-ready right after startup.

Seeded records include:

- Departments: Engineering, Human Resources, Finance
- Employees: Ava Patel, Rohan Mehta, Sneha Iyer, Arjun Shah, Niya Verma
- Tasks in all three statuses, including one unassigned task for assignment demos

Run the seeded local setup with:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Postman Collection

An import-ready collection is available at [Employee-Task-Management.postman_collection.json](/Users/abhishekjo/Documents/New project/postman/Employee-Task-Management.postman_collection.json:1).
