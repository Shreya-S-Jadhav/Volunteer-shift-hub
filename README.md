# Volunteer Shift Hub

Spring Boot REST API for managing organizer profiles and volunteer shift listings, persisted with Spring Data JPA and an H2 file-based relational database.

## Tech Stack
- Java 21
- Spring Boot 3.4.3 (Web, Data JPA, Validation)
- H2 Relational Database (file-based persistence)

## Setup & Database Instructions
1. Open the project in IntelliJ IDEA (or any Java 21 IDE with Maven support).
2. Run `edu.sst.volunteershifthub.VolunteerShiftHubApplication`.
3. The application starts on `http://localhost:8080`.
4. **Database**: Uses a file-based H2 database stored at `./data/volunteershifthub` (`jdbc:h2:file:./data/volunteershifthub`), so all records survive application restarts.
   - H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/volunteershifthub`, Username: `sa`, Password: *(empty)*).

## DTO, Validation & Pagination Design
- **Separate DTOs**: Both `OrganizerProfile` and `VolunteerShift` use dedicated `CreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response`, and `PageResponse` Java records in `edu.sst.volunteershifthub.dto`. Entities never leave the service/persistence layer.
- **Field Validation**:
  - `name` / `title`: required, nonblank, 2 to 100 characters after trimming.
  - `email`: required, valid email format, at most 254 characters.
  - `mission` / `description`: required, nonblank, 5 to 1000 characters after trimming.
  - `causes` / `tags`: array required on create/replace, 0 to 10 items, each nonblank and 1 to 40 characters after trimming (`[]` is allowed).
  - `ownerId`: required positive integer on listing create/replace.
- **PUT vs PATCH**:
  - `PUT` (`ReplaceRequest`) requires the full editable state and replaces all fields.
  - `PATCH` (`PatchRequest`) updates only supplied non-null fields. Omitted fields remain unchanged; an empty `{}` body is a valid no-op; `[]` clears `causes`/`tags`.
- **Pagination**:
  - All 5 collection endpoints accept `page` (default `0`, min `0`) and `size` (default `10`, range `1` to `100`), sorted by `id` ascending.
  - Returns `OrganizerProfilePageResponse` / `VolunteerShiftPageResponse` with `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.
- **Centralized Error Handling (`GlobalExceptionHandler`)**:
  - Returns `ErrorResponse` (`status`, `message`, `path`, `errors`).
  - `400 Bad Request` for validation failures, malformed JSON, wrong parameter types, or missing required parameters.
  - `404 Not Found` for missing profile, shift, or owner.
  - `409 Conflict` for duplicate organizer contact email (case-insensitive).
  - `405` / `415` preserved for framework HTTP errors.
  - `500 Internal Server Error` (`catchAll`) with safe message `"Internal server error"` and `{}` errors.

## Endpoint Examples

### Organizer Profiles (`/api/profiles`)
- `POST /api/profiles` -> `201 Created`
- `GET /api/profiles?page=0&size=10` -> `200 OK` (`OrganizerProfilePageResponse`)
- `GET /api/profiles/{id}` -> `200 OK`
- `PUT /api/profiles/{id}` -> `200 OK`
- `PATCH /api/profiles/{id}` -> `200 OK`
- `GET /api/profiles/search?tag=environment&page=0&size=10` -> `200 OK` (`OrganizerProfilePageResponse`)

### Volunteer Shifts (`/api/listings`)
- `POST /api/listings` -> `201 Created`
- `GET /api/listings?page=0&size=10` -> `200 OK` (`VolunteerShiftPageResponse`)
- `GET /api/listings/{id}` -> `200 OK`
- `PUT /api/listings/{id}` -> `200 OK`
- `PATCH /api/listings/{id}` -> `200 OK`
- `GET /api/listings/search?tag=cleanup&page=0&size=10` -> `200 OK` (`VolunteerShiftPageResponse`)
- `GET /api/listings/by-owner/{ownerId}?page=0&size=10` -> `200 OK` (`404` if owner does not exist)

## Verification Checklist
Import `postman_collection.json` into Postman to run all checks:
- [x] Valid Lab 02 create, read, replace, patch, and search requests
- [x] Invalid `POST`, `PUT`, `PATCH` payloads returning `400` with field `errors`
- [x] Invalid ID (`0`, `-1`, non-numeric) and invalid `page`/`size` returning `400`
- [x] All 5 paginated routes with `page`, `size`, empty results, and out-of-range pages
- [x] Missing resources (`404`), unknown owner (`404`), duplicate email (`409`), malformed JSON (`400`)
