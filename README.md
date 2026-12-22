# Campus Equipment Lending

Spring Boot Lab 02 implementation for the `edu.sst.campusequipmentlending` package.

## Repository

Public GitHub repository: https://github.com/Ran1t/Campus-Equipment-Lending

## Requirements

- Java 17+
- Maven Wrapper included

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`. The H2 database is file-backed at `data/campus-equipment-lending`; data survives application restarts. H2 Console is available at `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:file:./data/campus-equipment-lending`, username `sa`, and blank password.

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
7. Verify no-match searches return `[]`, unknown IDs and unknown owners return `404`, invalid bodies return `400`, and duplicate email create/update returns `409`.
8. Stop and restart; verify file-backed records remain.
9. Run `.\mvnw.cmd test`.

## Verification results

- `.\mvnw.cmd test` passed. The MockMvc integration test exercises create/list/read/replace/patch for both resources; mixed-case and no-match searches; profile and listing DTO responses; duplicate-email conflicts; invalid input; missing IDs and owners; owner lookups before and after transferring a listing; patch preservation; and explicit-null rejection.
- The integration test uses an isolated in-memory H2 database. Separately, the file-backed H2 sample profile and listing were read successfully after starting the application in a separate process, confirming data survives a process restart.
