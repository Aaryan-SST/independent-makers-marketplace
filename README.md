# Independent Makers Marketplace (Lab 02)

Spring Boot REST API for managing seller profiles and their product catalog listings.

## Tech Stack
- Java 17
- Spring Boot (Web, Data JPA, Validation)
- H2 file-backed relational database (`./data/marketplace-db`)

## Setup & Run
```bash
./mvnw spring-boot:run
```
The server runs at `http://localhost:8080`. The H2 Console is available at `http://localhost:8080/h2-console` (`JDBC URL: jdbc:h2:file:./data/marketplace-db`, username `sa`, empty password).

## Endpoints

### Seller Profiles (`/api/profiles`)
- `POST /api/profiles` — Create a seller profile (`201 Created`, `409` on duplicate email, `400` on invalid input)
- `GET /api/profiles` — List all profiles (`200 OK`)
- `GET /api/profiles/{id}` — Get a profile by ID (`200 OK`, `404` if missing)
- `PUT /api/profiles/{id}` — Replace full editable state (`200 OK`)
- `PATCH /api/profiles/{id}` — Partially update supplied fields (`200 OK`)
- `GET /api/profiles/search?tag={tag}` — Case-insensitive exact tag search (`200 OK`, `[]` if no match)

### Products (`/api/listings`)
- `POST /api/listings` — Create a product for an existing seller (`201 Created`, `404` if owner missing)
- `GET /api/listings` — List all products (`200 OK`)
- `GET /api/listings/{id}` — Get a product by ID (`200 OK`, `404` if missing)
- `PUT /api/listings/{id}` — Replace full editable state (`200 OK`)
- `PATCH /api/listings/{id}` — Partially update supplied fields (`200 OK`)
- `GET /api/listings/search?tag={tag}` — Case-insensitive exact tag search (`200 OK`, `[]` if no match)
- `GET /api/listings/by-owner/{ownerId}` — List products by owner (`200 OK`, `404` if owner missing)

## DTO & Update Rules
- Entities stay inside the persistence/service layers; controllers accept and return Java `record` DTOs (`CreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response`).
- **PUT** replaces the full editable state of the resource.
- **PATCH** updates only non-null fields; explicit `null` or omitted fields are ignored and preserve the existing stored value.

## Verification
Verified via `curl` against `http://localhost:8080`:
- Created `Clay Studio` (`clay@example.test`, tag `ceramics`) → `201`
- Created `Glazed tea mug` (tag `drinkware`, `ownerId: 1`) → `201`
- Mixed-case tag searches (`CERAMICS`, `Drinkware`) → `200`
- Owner lookup (`/api/listings/by-owner/1`) → `200`
- `PATCH /api/profiles/1` preserved unedited fields → `200`
- Error checks: duplicate email (`409`), unknown owner (`404`), unmatched search (`200 []`), blank name (`400`)
- Verified records persist across server restarts.
## Request Checklist
- [x] `POST /api/profiles` — Create `Clay Studio` (`clay@example.test`, tag `ceramics`) → `201 Created`
- [x] `GET /api/profiles` — List all profiles → `200 OK`
- [x] `GET /api/profiles/1` — Retrieve profile by ID → `200 OK`
- [x] `PUT /api/profiles/1` — Replace full editable state → `200 OK`
- [x] `PATCH /api/profiles/1` — Partial update preserves unedited fields → `200 OK`
- [x] `GET /api/profiles/search?tag=CERAMICS` — Case-insensitive tag search → `200 OK`
- [x] `POST /api/listings` — Create `Glazed tea mug` (`ownerId: 1`, tag `drinkware`) → `201 Created`
- [x] `GET /api/listings` — List all products → `200 OK`
- [x] `GET /api/listings/1` — Retrieve product by ID → `200 OK`
- [x] `PUT /api/listings/1` — Replace full editable state → `200 OK`
- [x] `PATCH /api/listings/1` — Partial update preserves unedited fields → `200 OK`
- [x] `GET /api/listings/search?tag=Drinkware` — Case-insensitive tag search → `200 OK`
- [x] `GET /api/listings/by-owner/1` — List products by owner → `200 OK`
- [x] Error checks: duplicate email (`409`), unknown owner (`404`), unmatched search (`200 []`), blank name (`400`)
- [x] Restart persistence verified against `./data/marketplace-db`
