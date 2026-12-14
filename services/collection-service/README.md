# collection-service

Owner: Person 4
Port: 8084 · Database: `collection_db` · Address: `/api/v1/collections`

Stores pickup jobs: which device, from which address, who asked, which collector, and the status.

## Run it
1. In MySQL Workbench: `CREATE DATABASE collection_db;`
2. Put your own MySQL password in `src/main/resources/application.properties` (never commit it — the repo keeps `your_password`).
3. Open this folder in IntelliJ, press the green Run arrow on `CollectionApplication`.
4. First start puts 6 example jobs in the table (`DataLoader`), so page 0 and page 1 both work.

## Endpoints
| Method | Address | Result |
|---|---|---|
| GET | `/api/v1/collections?page=0&size=5&sortBy=id&dir=asc` | 200, paged list |
| GET | `/api/v1/collections/{id}` | 200, or 404 |
| GET | `/api/v1/collections/search?address=colombo` | 200, partial, case-insensitive |
| GET | `/api/v1/collections/status?name=REQUESTED` | 200, or 400 for an unknown status |
| POST | `/api/v1/collections` | 201, new job always starts `REQUESTED` |
| PUT | `/api/v1/collections/{id}` | 200, 400 or 404 |
| DELETE | `/api/v1/collections/{id}` | 204, or 404 |

Statuses: `REQUESTED`, `ASSIGNED`, `PICKED_UP`, `DELIVERED`, `CANCELLED`.

## Business rule
Only a `REQUESTED` job can be assigned to a collector (`checkCanAssign` in `CollectionService`).
Anything else returns 400 with a plain-text message. `ASSIGNED`, `PICKED_UP` and `DELIVERED` also need a `collectorUsername`.

## Talking to other services (copied contract pattern, try/catch)
| When | Passport event (8088) | Device status (8081) |
|---|---|---|
| Job created | `COLLECTION_REQUESTED` (actor USER) | `AWAITING_COLLECTION` |
| Job becomes `DELIVERED` | `COLLECTION_COMPLETED` (actor COLLECTOR) | `IN_ASSESSMENT` |

If Passport or Device Registry is not running, the collection action still succeeds and a message prints in the console.
`ASSIGNED` and `PICKED_UP` have no Passport event because the agreed event list has none for them.

## Page and tests
- Page: `simple-frontend/collection.html`
- Postman: `documentation/postman/CircularLoop-Collection.postman_collection.json` (run in order on a fresh database)
