# Volunteer Shift Hub

A Spring Boot API for organizers and their volunteer shifts. Lab 02 uses Java 21, Maven, Spring Web, Spring Data JPA, Hibernate, and PostgreSQL.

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

The default JDBC URL is `jdbc:postgresql://localhost:5432/volunteer_shift_hub`. Set `DB_URL` to override it. Hibernate updates the development schema at startup and PostgreSQL retains data across application restarts.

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

PUT requires every editable field. PATCH preserves omitted fields, rejects explicit JSON null with 400, and accepts an empty array to clear tags. Tags match whole values without regard to case. Empty lists and searches return `[]`. Missing records and owners return 404, invalid requests return 400, and duplicate emails return 409.

## Architecture

Controllers bind HTTP inputs and delegate to services. Services check inputs and ownership, manage transactions, and map entities into response DTOs. Repositories handle persistence and bound JPQL tag searches. Each shift references a required organizer through a foreign key. Separate DTOs make the full and partial update contracts explicit and keep JPA entities out of HTTP responses.

## Verification

Import the Postman collection and run it against a clean local database. It covers the 13 routes and includes invalid input, missing records, unknown owners, explicit nulls, and duplicate emails. After running it, restart Spring Boot and rerun the retrieve requests with the saved IDs to check persistence.

Verified with Java 21 and PostgreSQL 17. Maven packaged the application successfully. All 23 live checks passed across the 13 routes, and both updated records were retrieved after restarting Spring Boot.

To reproduce from a clean database, run `node scripts/verify-api.mjs` with Node.js 18 or later. Set `API_URL` for a non-default port. The script prints the command to run after restarting the application.
