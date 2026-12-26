# Campus Equipment Lending

Spring Boot Lab 03 implementation for the `edu.sst.campusequipmentlending` package.

## Repository

Public GitHub repository: https://github.com/Ran1t/Campus-Equipment-Lending

## Requirements

- Java 17+
- Maven Wrapper included

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080` and connects to PostgreSQL at `localhost:5432`, database `campus_equipment_lending`, user `postgres` by default. Create that database in pgAdmin or with `CREATE DATABASE campus_equipment_lending;` before starting the app. Set your PostgreSQL password in the terminal before running Spring Boot:

```powershell
$env:DB_PASSWORD = "your-postgres-password"
.\mvnw.cmd spring-boot:run
```

The environment variables `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` can override the defaults. For example, `$env:DB_USERNAME = "postgres"`. `spring.jpa.hibernate.ddl-auto=update` creates or updates the application tables at startup. To inspect data, open the same PostgreSQL server in pgAdmin, expand `Databases > campus_equipment_lending > Schemas > public > Tables`, then use **View/Edit Data** on `lending_desk_profiles` or `equipment_items`.

## API

Profile endpoints:

- `POST /api/profiles`
- `GET /api/profiles`
- `GET /api/profiles/{id}`
- `PUT /api/profiles/{id}`
- `PATCH /api/profiles/{id}`
- `GET /api/profiles/search?tag=media`

Listing endpoints:

- `POST /api/listings`
- `GET /api/listings`
- `GET /api/listings/{id}`
- `PUT /api/listings/{id}`
- `PATCH /api/listings/{id}`
- `GET /api/listings/search?tag=camera`
- `GET /api/listings/by-owner/{ownerId}`

Creates return `201`; reads and updates return `200`. Missing resources return `404`, duplicate profile emails return `409`, and invalid input returns `400`.

Collection routes return `{content, page, size, totalElements, totalPages, first, last}` and accept `page` (default `0`, minimum `0`) and `size` (default `10`, range `1` to `100`). For example, `GET /api/listings?page=0&size=10` returns the first ten listings. Tag search is case-insensitive and results are sorted by generated ID.

Profile names and listing asset names must contain 2–100 characters after trimming. Contact email is required and valid, equipment summaries and listing descriptions must contain 5–1000 characters, and category arrays accept up to ten nonblank tags of up to 40 characters. Listing owner IDs must be positive and refer to an existing profile. PATCH accepts `{}` as a no-op, preserves omitted fields, rejects explicit `null` for required fields, and accepts an empty array to clear tags.

## DTO decisions

Profiles use `name`, `contactEmail`, `equipmentSummary`, and `supportedCategories`. Listings use `assetName`, `description`, `categories`, and `ownerId`. Separate create, replace, patch, and response records/classes keep persisted entities out of the API.

PUT requires the complete editable state. PATCH changes only fields present in the JSON body. An omitted field is preserved. An explicit `null` or blank value for required text fields, `ownerId`, or a category collection is rejected with `400`; explicit `null` for categories is rejected instead of silently clearing data. Explicit `null` for optional fields is not used because all editable fields are required.

## Verification checklist

1. Start the application and create a profile:
   `POST /api/profiles` with `{"name":"Media Lab Lending Desk","contactEmail":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","supportedCategories":["media"]}`.
2. Confirm the response ID and then `GET /api/profiles`, `GET /api/profiles/{id}`, and mixed-case `GET /api/profiles/search?tag=MEDIA`.
3. Create `Camera CAM-014` under that owner:
   `{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","categories":["camera"],"ownerId":1}`.
4. Verify `GET /api/listings/{id}`, mixed-case tag search, and owner lookup.
5. PUT both resources with complete replacement bodies; verify the supplied state.
6. PATCH only `description` on a listing and verify `assetName`, `categories`, and `ownerId` are preserved.
7. Verify no-match searches return a page with empty `content`, unknown IDs and unknown owners return `404`, invalid bodies return `400`, and duplicate email create/update returns `409`.
8. Stop and restart; verify PostgreSQL records remain.
9. Run `.\mvnw.cmd test`.

## Verification results

- `.\mvnw.cmd test` passed. The MockMvc integration test exercises create/list/read/replace/patch for both resources; mixed-case and no-match searches; paginated response shape; duplicate-email conflicts; invalid input; missing IDs and owners; owner lookups before and after transferring a listing; patch preservation; and explicit-null rejection.
- The integration test uses an isolated in-memory H2 database. The application uses PostgreSQL when run normally.
