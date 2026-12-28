# Home Repair Service Hub

Spring Boot application for Lab 03. It uses Java 25, Spring Boot 4.2.1, JPA, Jakarta Bean Validation, H2 for the default local database, centralized error handling (`GlobalExceptionHandler`), and paginated customer-profile and repair-request APIs.

## Run locally

Requirements: Java 25 and the included Maven Wrapper.

```powershell
cd C:\Users\hp\OneDrive\Desktop\SpringBoot_Project\Project
$env:JAVA_HOME="C:\Program Files\Java\jdk-25"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`. The default H2 database is in memory (`jdbc:h2:mem:homerepair`).

## Key endpoints

### Customer profiles (`/api/profiles`)
- `POST /api/profiles` — create profile
- `GET /api/profiles?page=0&size=10` — paginated list (sorted by `id` ascending)
- `GET /api/profiles/{id}` — get profile by positive ID
- `PUT /api/profiles/{id}` — full replacement
- `PATCH /api/profiles/{id}` — partial update (`{}` is a valid no-op; `[]` clears `tags`; explicit `null` for required fields returns `400`)
- `GET /api/profiles/search?tag=plumbing&page=0&size=10` — distinct tag search (case-insensitive, trimmed)

### Repair requests (`/api/listings`)
- `POST /api/listings` — create listing
- `GET /api/listings?page=0&size=10` — paginated list (sorted by `id` ascending)
- `GET /api/listings/{id}` — get listing by positive ID
- `PUT /api/listings/{id}` — full replacement
- `PATCH /api/listings/{id}` — partial update (`{}` is a valid no-op; `[]` clears `tags`; explicit `null` for required fields returns `400`)
- `GET /api/listings/search?tag=plumbing&page=0&size=10` — distinct tag search (case-insensitive, trimmed)
- `GET /api/listings/by-owner/{ownerId}?page=0&size=10` — paginated listings for an existing owner (`404` if owner does not exist)

## Validate and test

```powershell
.\mvnw.cmd clean test-compile
.\mvnw.cmd test
```

See `lab03.postman_collection.json` for Postman API checks covering valid CRUD, pagination, empty/out-of-range pages, tag search, PATCH semantics, validation failures, duplicate email (`409`), missing resources (`404`), and malformed requests (`400`).
