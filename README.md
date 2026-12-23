# Volunteer Shift Hub

A Spring Boot API for organizers and their volunteer shifts. Lab 03 builds on [the Lab 02 submission](https://github.com/Atharva2710/volunteer-shift-hub/tree/c703339cd938e1e7a825e54fc132ec6ac99300b4) with request validation, database pagination, and structured errors. It uses Java 21, Maven, Spring Web, Jakarta Bean Validation, Spring Data JPA, Hibernate, and PostgreSQL.

## Run locally

Create a PostgreSQL login and database with an administrator account:

```sql
CREATE ROLE volunteer LOGIN;
CREATE DATABASE volunteer_shift_hub OWNER volunteer;
```

In `psql`, use `\password volunteer` to set the password interactively. Run with Java 21:

```sh
export DB_USER=volunteer
read -rs DB_PASSWORD
export DB_PASSWORD
mvn spring-boot:run
```

The default JDBC URL is `jdbc:postgresql://localhost:5432/volunteer_shift_hub`. Set `DB_URL` to override it. Hibernate updates the development schema at startup, and PostgreSQL retains data across application restarts. The database account needs permission to manage that schema. Startup creates a unique index on `lower(email)`, which also protects against concurrent writes and direct database inserts. If an existing database contains case-insensitive duplicates from external writes, resolve them before starting Lab 03.

## APIs

| Method | Route | Success |
| --- | --- | --- |
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200 |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag={tag}` | 200 |
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200 |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag={tag}` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | 200 |

Create a profile with `{"organizationName":"River Cleanup Collective","email":"river-team@example.test","mission":"Organizes riverside cleanups","causes":["environment"]}`. The response includes those fields plus the generated `id`. Create a shift with `{"title":"Riverside sorting shift","description":"Saturday 09:00 at the east entrance","causeTags":["cleanup"],"ownerId":1}`, replacing 1 with the actual profile ID. The shift response adds its generated `id` and includes the owner ID.

### Validation and updates

| Field | Rule |
| --- | --- |
| `organizationName`, `title` | Nonblank, 2–100 characters after trimming |
| `email` | Valid email, at most 254 characters |
| `mission`, `description` | Nonblank, 5–1000 characters after trimming |
| `causes`, `causeTags` | Array of 0–10 nonblank strings, each 1–40 characters after trimming |
| `ownerId`, path IDs | Positive integers |
| Search `tag` | Required, nonblank, 1–40 characters after trimming |

POST and PUT require every editable field. PATCH preserves omitted fields, rejects explicit JSON null, and validates every supplied field. Send `{}` for a no-op or `{"causeTags":[]}` to clear a shift's tags. Failed writes leave stored data unchanged.

### Pagination

Both list routes, both search routes, and the listings-by-owner route accept `page` (zero-based, default 0) and `size` (1–100, default 10). Pages sort by generated ID ascending. Search matches whole tags without regard to case and counts each matching record once. An out-of-range page returns HTTP 200 with empty `content` and the true totals. With no matches, `totalPages` is 0 and both flags are true.

`GET /api/listings/search?tag=CLEANUP&page=0&size=1` can return:

```json
{
  "content": [
    {"id": 1, "title": "Riverside sorting shift", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 1}
  ],
  "page": 0,
  "size": 1,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

### Error responses

| HTTP | Meaning |
| --- | --- |
| 400 | Bean Validation failure, malformed request, or `InvalidRequestException` |
| 404 | `OrganizerProfileNotFoundException` or `VolunteerShiftNotFoundException` |
| 405 | Unsupported method |
| 409 | `DuplicateOrganizerProfileEmailException` |
| 415 | Unsupported request media type |
| 500 | Unexpected failure, logged on the server |

An invalid `GET /api/listings?page=-1` returns:

```json
{"status":400,"message":"Request validation failed","path":"/api/listings","errors":{"page":"must be greater than or equal to 0"}}
```

Non-field errors include `"errors":{}`. Unexpected failures use the message `Internal server error`.

## Architecture

Controllers bind HTTP inputs and delegate to services. Services check inputs and ownership, manage transactions, and map entities into response DTOs. Repositories handle persistence and bound JPQL tag searches. Each shift references a required organizer through a foreign key. Separate DTOs make the full and partial update contracts explicit and keep JPA entities out of HTTP responses.

## Verification

Run `mvn test` for the MockMvc test that simulates an unexpected service error and verifies the safe 500 body. Import the Postman collection and run it in order against a clean local database. The same requests can be checked with `node scripts/verify-api.mjs` using Node.js 18 or later. Set `API_URL` for a non-default port. The script prints the command to run after restarting the application with the same database.

Verified with Java 21 and PostgreSQL 17. Maven packaged the application and passed the MockMvc test. All 91 live HTTP checks passed across 13 routes, including all five paginated routes, a maximum integer page index, and 405 and 415 responses. Both updated records survived restart, records created by Lab 02 were readable in Lab 03, and a direct PostgreSQL write confirmed the database rejects a case-insensitive duplicate email.
