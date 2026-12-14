# analytics-service

Owner: Person 9
Port: 8089 · Database: `analytics_db` · Address: `/api/v1/summaries`

Tracks CircularLoop summary counts across categories (`REGISTERED`, `DONATED`, `REPAIRED`, `REFURBISHED`, `HARVESTED`, `RECYCLED`).

## Run it
1. In MySQL Workbench: `CREATE DATABASE analytics_db;`
2. Put your own MySQL password in `src/main/resources/application.properties` (never commit it — the repo keeps `your_password`).
3. Open `services/analytics-service/pom.xml` in IntelliJ and press the green Run arrow on `AnalyticsApplication`.
4. First start loads 6 example rows automatically (`DataLoader`), so page 0 and page 1 both work.

## Endpoints
| Method | Address | Result |
|---|---|---|
| GET | `/api/v1/summaries?page=0&size=5&sortBy=id&dir=asc` | 200, paged list |
| GET | `/api/v1/summaries/{id}` | 200, or 404 |
| GET | `/api/v1/summaries/search?category=RE` | 200, partial, case-insensitive |
| GET | `/api/v1/summaries/category?name=REGISTERED` | 200, or 400 for an unknown category |
| POST | `/api/v1/summaries` | 201, or 400 |
| PUT | `/api/v1/summaries/{id}` | 200, 400 or 404 |
| DELETE | `/api/v1/summaries/{id}` | 204, or 404 |

## Business rule
When updating a summary record, the count can only increase by a positive number (`updateSummary` in `SummaryService`).
Anything less than or equal to the current count returns 400 with a plain-text message.

## Page and tests
- Page: `simple-frontend/analytics.html`
- Postman: `documentation/postman/CircularLoop-Analytics.json` (run in order on a fresh database)
