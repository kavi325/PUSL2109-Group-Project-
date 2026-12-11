# passport-service
Owner: Person 8
Purpose: Append-only diary of events per device
Database: `passport_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)

## Run locally

The service listens on port `8088`. Its default database connection is
`jdbc:postgresql://localhost:5432/passport_db` with username `circular` and
password `change_me`. These values can be overridden with `DB_URL`,
`DB_USERNAME`, and `DB_PASSWORD`; `SERVER_PORT` can override the port.

From the repository root, start PostgreSQL:

```sh
docker compose up -d postgres
```

On the first start with a fresh PostgreSQL data volume, the init scripts create
`passport_db`, its schema, and the demo data. Then start the service:

```sh
cd services/passport-service
mvn spring-boot:run
```

Run the tests from `services/passport-service`:

```sh
mvn test
```

- Swagger UI: <http://localhost:8088/swagger-ui.html>
- Health check: <http://localhost:8088/actuator/health>

## REST endpoints

All routes use the `/api/passports` base path.

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/passports` | List passport summaries |
| `POST` | `/api/passports` | Create a passport and its initial `REGISTERED` event |
| `GET` | `/api/passports/{passportId}` | Get a passport and its complete timeline |
| `GET` | `/api/passports/device/{deviceId}` | Get a device timeline; optional `eventType` query parameter filters displayed events |
| `POST` | `/api/passports/device/{deviceId}/events` | Append an event to a device timeline |
| `GET` | `/api/passports/parts/{partId}/history` | Get chronological history for a part |

The diary is append-only. Events cannot be updated or deleted, and no new event
can be added after `CLOSED`.

## Frontend Integration

The frontend passport UI is available at `/passports` and
`/passports/device/:deviceId`. Its API base URL can be configured with
`VITE_PASSPORT_API_URL`; the default is
`http://localhost:8088/api/passports`. Once api-gateway routing is enabled,
this can be switched to `http://localhost:8080/api/passports`.

## Seeded demo IDs

The init script seeds the following devices and passports:

| Demo device | Device UUID | Passport UUID |
|---|---|---|
| Dell Latitude 5490 | `10000000-0000-0000-0000-000000000001` | `80000000-0000-0000-0000-000000000001` |
| Samsung Galaxy A32 | `10000000-0000-0000-0000-000000000002` | `80000000-0000-0000-0000-000000000002` |
| HP Pavilion 15 | `10000000-0000-0000-0000-000000000003` | `80000000-0000-0000-0000-000000000003` |
| Samsung Galaxy J7 | `10000000-0000-0000-0000-000000000004` | `80000000-0000-0000-0000-000000000004` |
| Lenovo Tab M10 | `10000000-0000-0000-0000-000000000005` | `80000000-0000-0000-0000-000000000005` |

The demo RAM part UUID is
`30000000-0000-0000-0000-000000000001`.
