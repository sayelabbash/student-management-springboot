# Student Management System — REST API

A Spring Boot REST API for managing student records: CRUD operations, search by name/course,
input validation, and centralized exception handling.

## Tech Stack

- Java 17
- Spring Boot 3.3.4 (Web, Data JPA, Validation)
- H2 in-memory database (swap for MySQL/Postgres easily — see below)
- Lombok
- Maven

## Project Structure

```
src/main/java/com/example/studentmanagement/
├── StudentManagementApplication.java   # entry point
├── controller/StudentController.java   # REST endpoints
├── service/StudentService.java         # business logic
├── repository/StudentRepository.java   # Spring Data JPA repo
├── model/Student.java                  # JPA entity
├── dto/StudentRequest.java             # request payload + validation
├── exception/                          # custom exceptions + @RestControllerAdvice
└── config/DataSeeder.java              # loads 3 sample students on startup
```

## Running It

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. Three sample students are seeded automatically.
Browse the DB directly at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:studentdb`, user `sa`, no password).

Run tests:

```bash
mvn test
```

## API Endpoints

| Method | Path                              | Description                          |
|--------|------------------------------------|---------------------------------------|
| POST   | `/api/v1/students`                 | Create a student                      |
| GET    | `/api/v1/students`                 | List all students                     |
| GET    | `/api/v1/students/{id}`            | Get one student by id                 |
| PUT    | `/api/v1/students/{id}`            | Update a student                      |
| DELETE | `/api/v1/students/{id}`            | Delete a student                      |
| GET    | `/api/v1/students/search?keyword=` | Search by first name, last name, or course |
| GET    | `/api/v1/students/course/{course}` | Filter by course                      |
| GET    | `/api/v1/students/status/{status}` | Filter by status (ACTIVE/GRADUATED/SUSPENDED/WITHDRAWN) |

### Create a student

```bash
curl -X POST http://localhost:8080/api/v1/students \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Meera",
    "lastName": "Iyer",
    "email": "meera.iyer@example.com",
    "phoneNumber": "+91-9000011111",
    "dateOfBirth": "2003-02-15",
    "course": "Data Science",
    "enrollmentDate": "2023-08-01",
    "gpa": 3.7
  }'
```

### Search

```bash
curl "http://localhost:8080/api/v1/students/search?keyword=computer"
```

### Validation error example

Posting with a blank first name or invalid email returns `400 Bad Request`:

```json
{
  "timestamp": "2026-08-14 10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/students",
  "details": [
    "email: Email should be valid",
    "firstName: First name is required"
  ]
}
```

### Not found example

`GET /api/v1/students/99999` when no such student exists returns `404`:

```json
{
  "timestamp": "2026-08-14 10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 99999",
  "path": "/api/v1/students/99999"
}
```

## Switching to MySQL or PostgreSQL

1. Replace the H2 dependency in `pom.xml` with the MySQL or PostgreSQL driver.
2. Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

3. Remove or keep `spring.jpa.hibernate.ddl-auto=update` depending on whether you want
   Hibernate to auto-create tables (fine for dev, use migrations like Flyway for production).

## Notes on Design Choices

- **DTO separation**: `StudentRequest` is the request payload (validated) so internal entity
  fields (like `id`) can't be set by clients.
- **Global exception handling**: `@RestControllerAdvice` centralizes 400/404/409/500 responses
  in one consistent JSON shape instead of scattering try/catch in the controller.
- **Duplicate email check**: enforced at the service layer (`409 Conflict`) as well as the DB
  (`unique = true`) as a safety net.
- **Status enum**: `ACTIVE/GRADUATED/SUSPENDED/WITHDRAWN` models a realistic student lifecycle
  beyond simple CRUD.
