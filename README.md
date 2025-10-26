# Device Service

Spring Boot service for managing registered devices. It exposes CRUD style REST endpoints, persists data to PostgreSQL, applies Flyway migrations, and serves OpenAPI docs via Swagger UI.

## Requirements

* Java 21
* Maven 3.9+
* Docker (for Postgres or running everything via Docker Compose)

## Running locally

### Using Maven

```bash
./mvnw spring-boot:run
```

Default DB credentials are set in `application.yml` (`myuser` / `secret` on `postgres:5432`). Update or export `SPRING_DATASOURCE_*` env vars if you want different values.

### Using Docker Compose

```bash
docker compose up --build
```

This builds the app image, starts Postgres, and wires up env vars so the app connects to the containerized database.

## Tests

Run everything (unit + integration) with Testcontainers:

```bash
./mvnw test
```

`DeviceServiceSoftDeleteIntegrationTest` spins up a PostgreSQL container, so Docker must be running locally.

## API docs

Swagger UI: `http://localhost:8080/swagger-ui`

Raw OpenAPI JSON: `http://localhost:8080/api/docs`

## Key features

* Create, update (full or patch), fetch (single/all/by brand/by state), and soft delete devices.
* Domain validation guards:
  * `creationTime` is immutable.
  * Name/brand cannot change while a device is `IN_USE`.
  * `IN_USE` devices cannot be deleted.
* Soft deletes flag records instead of removing them; repository queries filter on `deleted = false`.
* Flyway migration creates the `devices` table and enum type.
* Unit tests cover service logic and controller mappings; integration tests hit the real database.

## TODO

- [ ] Security layer - Authentication/authorisation (user management is out-of-scope so not covered)
- [ ] Auditable Hibernate callback into the security context to populate created/updated by fields (depends on security layer)
