# Spring Boot Microservice Starter

A clean, production-style base for a Spring Boot microservice, ready to extend one entity at a time, by your team or with AI coding tools.

It ships with one complete example entity, **Order**, showing every layer: database migration, entity, repository, service, REST controller, validation, error handling, API docs and tests. New entities copy the same pattern.

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 21 (runs on newer JDKs too) |
| Framework | Spring Boot 4.2 (Spring MVC, Spring Data JPA, Validation, Actuator) |
| Database | PostgreSQL, schema managed by Flyway migrations |
| API docs | springdoc-openapi (Swagger UI) |
| Tests | JUnit 5, Mockito, MockMvc (`@WebMvcTest`) |
| Build | Maven, via the included Maven Wrapper |

## Requirements

- **JDK 21 or newer.** Maven itself is **not** needed: the Maven Wrapper (`mvnw` / `mvnw.cmd`) downloads the right Maven version on first use.
- **PostgreSQL** (only for running the service; the tests don't need it).

Commands below use `.\mvnw.cmd` (Windows). On macOS/Linux use `./mvnw` instead.

## Run it locally

**1. Create a database** (once):

```sql
CREATE DATABASE starter_db;
```

**2. Set the connection details** as environment variables (PowerShell example):

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/starter_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-password"
```

**3. Start the service:**

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway creates the tables on first start.

**4. Open the API docs:** http://localhost:8091/swagger-ui.html

Health check: http://localhost:8091/actuator/health

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/starter_db` | JDBC URL |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | *(empty)* | Database password. Always set it through the environment, never in a file |
| `SERVER_PORT` | `8091` | HTTP port |

## API overview

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/api/orders` | Create an order | `201 Created` + `Location` header |
| `GET` | `/api/orders/{id}` | Get one order | `200 OK` |
| `GET` | `/api/orders?status=NEW&page=0&size=20` | List orders, newest first (status optional, size capped at 100) | `200 OK` |
| `PUT` | `/api/orders/{id}` | Replace an order's details | `200 OK` |
| `DELETE` | `/api/orders/{id}` | Delete an order | `204 No Content` |

Example request:

```json
POST /api/orders
{ "customerName": "Acme Ltd", "total": 250.00 }
```

### Error format

Every error uses the same JSON shape:

```json
{ "error": "validation_failed", "fields": { "total": "total must be greater than 0" } }
```

| Status | `error` code | When |
|---|---|---|
| 400 | `validation_failed` | Invalid fields (details in `fields`) or a bad path value |
| 400 | `invalid_request_body` | Malformed JSON or an unknown enum value |
| 404 | `order_not_found` | No order with that id |
| 409 | `data_conflict` | A database constraint was violated |
| 500 | `internal_error` | Unexpected error (details are logged, never returned) |

## Run the tests

```powershell
.\mvnw.cmd test
```

Tests need no database: the service is tested with Mockito and the controller with `@WebMvcTest`.

## Project structure

```
src/main/java/com/starter/
├── StarterApplication.java
├── config/       AppConfig: Clock bean, OpenAPI info
├── controller/   REST endpoints (HTTP only, no business logic)
├── service/      business rules and transactions
├── repository/   Spring Data JPA interfaces
├── entity/       JPA entities and enums
├── record/       request / response records (DTOs) and ErrorResponse
└── exception/    custom exceptions + GlobalExceptionHandler
src/main/resources/
├── application.yaml
└── db/migration/ Flyway SQL migrations (V1__..., V2__...)
```

## Extending the project

See **[AGENTS.md](AGENTS.md)** for the conventions and a step-by-step guide to adding a new entity. AI coding tools (Claude Code, GitHub Copilot, Cursor and others) can read that file and follow the same patterns.
