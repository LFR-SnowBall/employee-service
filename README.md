# Employee Service

Employee Service is a small REST API for employee records. It covers the usual CRUD operations, partial updates, bulk creation, and a case-insensitive name search. The project uses Java 17 and Spring Boot 2.7.18, with H2 and Flyway for persistence, springdoc for the API documentation, and HTTP Basic authentication.

I kept the scope deliberately small: a complete CRUD flow with clear validation and error handling, rather than a larger service with unfinished edges. The parts worth reviewing are the validation rules, the error contract, and the way partial updates are handled.

## Stack

- Java 17, Spring Boot 2.7.18 (Web, Data JPA, Validation, Security, Actuator)
- H2 in MySQL mode by default, optional MySQL 8 profile, Flyway migrations, `ddl-auto: validate`
- Lombok for DTO boilerplate
- springdoc-openapi 1.7.0
- JUnit 5, Mockito, AssertJ, Spring Security Test, JaCoCo

## Running the application

You need JDK 17. The Maven wrapper is included.

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. Every `/employees` endpoint requires HTTP Basic authentication. The default profile uses the demo credentials `employee` / `employee`; override them with `APP_SECURITY_USERNAME` and `APP_SECURITY_PASSWORD`.

- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (use the **Authorize** button with the same credentials)
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`
- H2 console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:employees;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
  - User: `sa`
  - Password: leave empty

The default profile uses an in-memory database, so data is lost when the application stops. Flyway creates the schema on startup and Hibernate only validates it.

### Running against MySQL

The `mysql` profile expects a running MySQL 8 instance. Create the database and provide a user with access to it, then start the application with the profile:

```bash
mysql -u root -p -e 'CREATE DATABASE IF NOT EXISTS employees;'

SPRING_PROFILES_ACTIVE=mysql \
SPRING_DATASOURCE_USERNAME=employee \
SPRING_DATASOURCE_PASSWORD=employee \
./mvnw spring-boot:run
```

The default URL is `jdbc:mysql://localhost:3306/employees`. Override `SPRING_DATASOURCE_URL` if your instance uses another host or port. Flyway creates the schema on startup, just like the default profile.

To build the jar:

```bash
./mvnw clean package
java -jar target/employee-service-1.2.0-SNAPSHOT.jar
```

### Running with Docker Compose

The repository includes a multi-stage image and a Compose setup with MySQL 8 and an optional Adminer UI.

```bash
cp .env.example .env
docker compose up --build -d
curl http://localhost:8080/actuator/health
curl -u employee:employee http://localhost:8080/employees
```

The API credentials come from `APP_SECURITY_USERNAME` and `APP_SECURITY_PASSWORD`. See [docs/docker-mysql.md](docs/docker-mysql.md) for ports, database access, reset commands and troubleshooting.

### Local pipeline

CI/CD is covered locally instead of through a hosted workflow. The sequence is:

```bash
./mvnw -B -ntp verify
docker compose up --build -d
curl -fsS http://localhost:8080/actuator/health
curl -fsS -u employee:employee http://localhost:8080/employees
```

`verify` compiles the code and runs the test suite with JaCoCo coverage. The Compose command rebuilds the jar in the multi-stage image, starts MySQL 8, waits for its health check, and then starts the API. Tests are not part of the image build, so the Maven step is the test gate.

## Endpoints

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/employees` | Create one employee or a list of employees | 201 |
| GET | `/employees` | List all employees | 200 |
| GET | `/employees/{id}` | Get one employee by id | 200 |
| GET | `/employees/search?name=...` | Search by name, case-insensitive partial match | 200 |
| PUT | `/employees/{id}` | Update the provided fields only | 200 |
| DELETE | `/employees/{id}` | Delete an employee | 204 |

`POST /employees` accepts either a single JSON object or an array. The response is always an array, including when a single employee was sent.

Dates in requests use `dd-MM-yyyy`. The read-only timestamps in responses use `dd-MM-yyyy HH:mm:ss`.

All `/employees` endpoints require HTTP Basic authentication. The OpenAPI paths, Swagger UI, and `/actuator/health` and `/actuator/info` are public.

## Security

The API uses HTTP Basic with a single in-memory user. The password is stored with BCrypt, and the security context is stateless, so no session cookie is created between requests.

- Default credentials: `employee` / `employee`
- Override them with `APP_SECURITY_USERNAME` and `APP_SECURITY_PASSWORD`
- A request without valid credentials receives `401` with `WWW-Authenticate: Basic` and the same `ErrorResponse` body used by the rest of the API
- The in-memory user is enough for the exercise; a real deployment would use a database or an external identity provider

The demo credentials are intentionally simple so the API can be reviewed without setup. Set the environment variables before exposing the service outside a local environment.

## Request logging

Every request receives an `X-Request-Id`. A valid incoming value is reused; otherwise the filter generates one. The same id is placed in the MDC and returned in the response, so a client can correlate a call with its log line.

The filter logs method, path, status, duration, and the allowlisted headers `Content-Type`, `Accept`, and `User-Agent`. `Authorization` is logged only as `present` or `absent`; its value never reaches the logs.

## Postman collection

Import [`docs/postman/employee-service.postman_collection.json`](docs/postman/employee-service.postman_collection.json) to try every endpoint without writing requests by hand. The `baseUrl` variable defaults to `http://localhost:8080`; `employeeId` and `searchTerm` drive the requests that need a path id or a query. The collection sends HTTP Basic credentials from the `username` and `password` variables, which default to the demo user. The **Security** folder includes a request without credentials and the public health check.

## Examples

The examples use the demo credentials. Replace them if you changed the environment variables.

Create one employee:

```bash
curl -i -u employee:employee -X POST http://localhost:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{
    "firstsName": "Luis",
    "secondName": "Fernando",
    "surname": "Real",
    "surname2": "Jaimes",
    "age": 28,
    "gender": "MALE",
    "birthdate": "24-10-1997",
    "position": "Backend Engineer"
  }'
```

Create several employees in one call:

```bash
curl -i -u employee:employee -X POST http://localhost:8080/employees \
  -H 'Content-Type: application/json' \
  -d '[
    {
      "firstsName": "Ana",
      "surname": "Perez",
      "age": 29,
      "gender": "FEMALE",
      "birthdate": "02-09-1997"
    },
    {
      "firstsName": "Carlos",
      "surname": "Lopez",
      "age": 41,
      "gender": "MALE",
      "birthdate": "11-01-1985",
      "active": false
    }
  ]'
```

List and search:

```bash
curl -u employee:employee http://localhost:8080/employees
curl -u employee:employee 'http://localhost:8080/employees/search?name=luis'
```

Partial update. Only the fields in the body are changed:

```bash
curl -i -u employee:employee -X PUT http://localhost:8080/employees/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "position": "Senior Backend Engineer",
    "active": false
  }'
```

Delete:

```bash
curl -i -u employee:employee -X DELETE http://localhost:8080/employees/1
```

A missing employee returns `404` with a body like this:

```json
{
  "timestamp": "2026-12-05T10:15:30.123",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id 999",
  "path": "/employees/999"
}
```

Validation failures return `400` with the same shape. In a bulk request the message includes the failing position, for example `Employee[1]: must not be blank`.

A request without credentials returns `401`:

```json
{
  "timestamp": "2026-12-05T10:15:30.123",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required",
  "path": "/employees"
}
```

## Evidence of operation

Screenshots of the main flows are in [`docs/evidence`](docs/evidence/README.md): create (single and bulk), list, search, partial update, delete, not found, validation error, and Swagger UI.

## Design decisions

**Three layers, not hexagonal.** The exercise asks for a CRUD API and clean code, not a specific architecture. I kept `controller -> service -> repository`, with a mapper between DTOs and the entity. It keeps the boundaries clear without adding ports and adapters that the problem does not need.

**DTOs are separate from the entity.** The request DTO carries only client-settable fields. The response DTO adds `id` and the audit timestamps, so the entity is never serialized directly. This also keeps validation and JSON concerns out of the persistence model.

**Validation groups.** Create and partial update have different rules. `OnCreate` requires the mandatory fields; `OnUpdate` only checks values and uses a class-level `@AssertTrue` to reject an empty body. Bulk creation validates each element manually so the response can point to `Employee[i]` instead of returning a generic error.

**One error contract.** All errors use `ErrorResponse`: `timestamp`, `status`, `error`, `message`, and `path`. `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler` and overrides `handleExceptionInternal`, so framework errors such as `405` and `415` keep their normal status and headers while still using the same body.

**Security at the filter chain.** Authentication is handled by Spring Security before the controller, so the employee code has no credentials or authorization checks. The entry point writes the same `ErrorResponse` body on `401`, and the OpenAPI definition declares the Basic scheme so Swagger UI can send credentials.

**Search in the database.** I used a derived query with `ContainingIgnoreCase` over the four name fields. There is no `findAll().stream().filter()` in the service. The query is visible in the repository interface and can use an index later.

**Partial update semantics.** A `null` field means "leave it unchanged". That is why `active` is a `Boolean` and not a primitive: `false` is a real value, while `null` means the field was not sent. The entity is loaded inside a transaction, modified, and flushed; Hibernate's dirty checking writes the update. A field cannot be cleared with this contract, only changed.

**Dates and timestamps.** `birthdate` is a `LocalDate` with `dd-MM-yyyy` format in requests and responses. `hireDate` is set when the employee is created. `createdAt` is immutable and `updatedAt` is refreshed on update. None of these is accepted in the request DTO.

**Schema management.** Flyway owns the schema through `V1__create_employees.sql`, and Hibernate runs with `ddl-auto: validate`. H2 uses MySQL compatibility mode so the SQL stays close to what a MySQL deployment would use. The `mysql` profile points Flyway at a real MySQL 8 database.

## Tests

```bash
./mvnw test
```

The test suite is organized by layer:

- `EmployeesServiceTest` mocks the repository with Mockito.
- `EmployeesControllerTest` uses `@WebMvcTest` for HTTP status codes and validation groups.
- `SecurityConfigTest` checks that employee endpoints require authentication, valid credentials pass, and the public paths stay open.
- `EmployeeRepositoryTest` uses `@DataJpaTest` for the search query.
- `EmployeeMapperTest` covers the default `active` value and the partial-update mapping.

JaCoCo runs with the tests. The HTML report is generated at `target/site/jacoco/index.html`.

## Assumptions and limitations

- Authentication is HTTP Basic with one in-memory user. There is no authorization model or user registry.
- The demo credentials default to `employee` / `employee`; set the environment variables outside local use.
- The default database is in-memory H2. The `mysql` profile is available for MySQL 8 and reads its connection settings from environment variables.
- Listing employees is not paginated. The endpoint returns the full table.
- Partial updates cannot clear a field. Sending `null` means "do not change it".
- Deleting an employee is physical. The `active` flag is not a soft-delete mechanism.
- `age` is stored as received. It is not derived from `birthdate`, so the two values can disagree.
- Timestamps use the server's local time. There is no timezone configuration.
- There is no optimistic locking or `@Version` field.
- Validation messages are fixed to English in `application.yaml` so responses do not depend on the JVM locale.

## What I would do next

- Add pagination and basic filters to the list endpoint.
- Move the in-memory user to a database or an external identity provider and add roles.
- Add optimistic locking for concurrent updates.
- Use Testcontainers to run the repository tests against MySQL.
- Add structured JSON logging and a few business metrics.
- Wire the local pipeline into a hosted CI provider and publish coverage.
- Add request and response examples to the OpenAPI definition.

## Field mapping

The exercise uses Spanish field names. The API uses English names throughout.

| Exercise field | API field | Notes |
|---|---|---|
| Primer nombre | `firstsName` | Required on create, max 60 |
| Segundo nombre | `secondName` | Optional, max 60 |
| Apellido paterno | `surname` | Required on create, max 60 |
| Apellido materno | `surname2` | Optional, max 60 |
| Edad | `age` | Required on create, minimum 0 |
| Sexo | `gender` | Required on create; `MALE`, `FEMALE`, `OTHER` |
| Fecha de nacimiento | `birthdate` | Required on create, must be in the past |
| Puesto | `position` | Optional, max 80 |
| Fecha de alta | `hireDate` | Generated on create, read-only |
| Estatus | `active` | Defaults to `true`; optional on create |

`id`, `createdAt`, and `updatedAt` are audit fields added by the service and are read-only.

## Project layout

```
src/main/java/com/example/desarrollador/java/senior/exam
├── config
├── constants
├── controller
├── dto
├── entity
├── exception
├── logging
├── mapper
├── repository
├── service
└── validation
```

SQL migrations live in `src/main/resources/db/migration`.