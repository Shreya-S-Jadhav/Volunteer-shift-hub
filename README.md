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

## DTO & Update Design Decisions
- **Separate DTOs**: Both `OrganizerProfile` and `VolunteerShift` use dedicated `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` Java records in `edu.sst.volunteershifthub.dto`. Entities never leave the service/persistence layer.
- **PUT vs PATCH**:
  - `PUT` (`ReplaceRequest`) requires the full editable state and replaces all fields.
  - `PATCH` (`PatchRequest`) updates only supplied non-null fields.
  - **Explicit `null` handling**: Any field sent as `null` (or omitted) in a `PATCH` request is treated as "no change" and preserves the existing stored value. Non-null blank strings or empty tag/cause lists return `400 Bad Request`.
- **Status Codes**:
  - `201 Created` on `POST`
  - `200 OK` on `GET`, `PUT`, `PATCH`
  - `400 Bad Request` on invalid input
  - `404 Not Found` on missing profile, shift, or owner
  - `409 Conflict` on duplicate organizer contact email (case-insensitive)

## Endpoint Examples

### Organizer Profiles (`/api/profiles`)
- **Create** (`POST /api/profiles`) -> `201 Created`
```json
{
  "name": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```
- **List all** (`GET /api/profiles`) -> `200 OK`
- **Get by ID** (`GET /api/profiles/1`) -> `200 OK`
- **Replace** (`PUT /api/profiles/1`) -> `200 OK`
- **Patch** (`PATCH /api/profiles/1`) -> `200 OK`
```json
{
  "mission": "Organizes weekly riverside cleanups"
}
```
- **Search by tag** (`GET /api/profiles/search?tag=ENVIRONMENT`) -> `200 OK` (case-insensitive, distinct)

### Volunteer Shifts (`/api/listings`)
- **Create** (`POST /api/listings`) -> `201 Created`
```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "tags": ["cleanup"],
  "ownerId": 1
}
```
- **List all** (`GET /api/listings`) -> `200 OK`
- **Get by ID** (`GET /api/listings/1`) -> `200 OK`
- **Replace** (`PUT /api/listings/1`) -> `200 OK`
- **Patch** (`PATCH /api/listings/1`) -> `200 OK`
- **Search by tag** (`GET /api/listings/search?tag=CLEANUP`) -> `200 OK` (case-insensitive, distinct)
- **Find by owner** (`GET /api/listings/by-owner/1`) -> `200 OK` (`404` if owner does not exist)

## Verification Checklist
Import `postman_collection.json` into Postman to run all checks:
- [x] Create `OrganizerProfile` (`201`) and `VolunteerShift` (`201`)
- [x] List (`GET /api/profiles`, `GET /api/listings`) and retrieve by ID (`200`)
- [x] Full replace with `PUT` (`200`) and partial update with `PATCH` (`200`) preserving omitted/`null` fields
- [x] Mixed-case tag search (`?tag=EnViRoNmEnT`, `?tag=ClEaNuP`) and no-match search returning `[]`
- [x] Owner lookup (`GET /api/listings/by-owner/{ownerId}`) for existing (`200`) and unknown (`404`) owner
- [x] Error handling: invalid input (`400`), missing record (`404`), duplicate email (`409`)
- [x] Restart persistence: records remain after restarting `VolunteerShiftHubApplication`
