# Independent Makers Marketplace

Spring Boot REST API for a directory of sellers and a catalog of their products (Lab 02).

## Setup

You need Java 21 or newer and PostgreSQL.

1. Create the database user and database (run in `psql` as an admin user, with your own password):

   ```sql
   CREATE USER makers WITH PASSWORD 'your-password';
   CREATE DATABASE makers_marketplace OWNER makers;
   ```

2. Set the password in the terminal you will start the app from:

   ```bash
   export DB_PASSWORD=your-password      # macOS / Linux / Git Bash
   $env:DB_PASSWORD = "your-password"    # PowerShell
   ```

3. Start the app from this folder:

   ```bash
   ./mvnw spring-boot:run
   ```

The API runs at `http://localhost:8080`. Hibernate creates the tables on the first start and keeps the data on later starts. The connection settings are in `src/main/resources/application.properties`.

Run the tests with `./mvnw test`. They use an in-memory H2 database, so PostgreSQL is not needed.

## Endpoints

| HTTP | Path | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Get a profile |
| PUT | `/api/profiles/{id}` | Replace a profile |
| PATCH | `/api/profiles/{id}` | Change some fields |
| GET | `/api/profiles/search?tag=` | Find profiles by tag |
| POST | `/api/listings` | Create a listing |
| GET | `/api/listings` | List listings |
| GET | `/api/listings/{id}` | Get a listing |
| PUT | `/api/listings/{id}` | Replace a listing |
| PATCH | `/api/listings/{id}` | Change some fields |
| GET | `/api/listings/search?tag=` | Find listings by tag |
| GET | `/api/listings/by-owner/{ownerId}` | List an owner's listings |

Status codes: 201 for create, 200 for reads and updates, 400 for invalid input, 404 for a missing record or owner, 409 for an email that is already used.

### Examples

```http
POST /api/profiles
Content-Type: application/json

{
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

```http
POST /api/listings
Content-Type: application/json

{
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

Response (201):

```json
{
  "id": 1,
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

```http
GET /api/listings/search?tag=DrinkWare
GET /api/listings/by-owner/1
```

## DTO decisions

- Each resource has its own create, replace, patch and response DTO. Entities are never returned by a controller.
- Request DTOs have no `id`, because the database generates it.
- **PUT** needs every editable field. `tags` may be an empty list.
- **PATCH** changes only the fields that are sent. An explicit `null` is treated the same as a missing field, so it changes nothing. Blank text is rejected with 400. Send `"tags": []` to clear the tags.
- `ownerId` is only in the create DTO. A listing stays with the seller who created it, so an `ownerId` sent in PUT or PATCH is ignored.
- Emails are compared without regard to case, so `CLAY@example.test` conflicts with `clay@example.test`.
- Tag search matches the whole tag without regard to case and returns each record once.

## Verification results

`postman_collection.json` covers every endpoint and the error cases. Run it in order against an empty database.

| Check | Result |
|---|---|
| `./mvnw test` (H2) | 8 tests passed |
| Postman collection run with Newman against PostgreSQL 18 | 22 requests, 37 assertions, all passed |
| Create, list, get, replace, patch, search for both modules | Passed |
| Patching one field keeps the others, explicit `null` ignored | Passed |
| Mixed-case tag search, search with no results | Passed (200, empty array for no results) |
| Invalid input, missing record, duplicate email | 400, 404, 409 |
| Listings for an existing and an unknown owner | 200, 404 |
| Records after restarting the app on PostgreSQL | Same data returned |


testing and readme is fully assisted by ai.
