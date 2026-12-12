# CircularLoop - Facilities (Person 7) - Spring Boot

Directory of collection points, repair shops, recovery centres and recycling facilities.
Only admin-verified places are shown to the public.

## Run
1. Install JDK 17 (or newer) and open this folder as a Maven project (IntelliJ or VS Code).
2. Run `FacilityApplication` (or `mvn spring-boot:run`).
3. Open http://localhost:5007

## API
| Method | URL | Who |
|---|---|---|
| GET | /api/facilities?type=&area=&accepts=&q=&page=&limit= | everyone (verified only) |
| GET | /api/facilities/{id} | everyone (verified only) |
| GET | /api/facilities/pending | admin |
| GET | /api/facilities/mine | facility, admin |
| POST | /api/facilities | facility, admin (starts unverified) |
| PUT | /api/facilities/{id} | owner or admin |
| PATCH | /api/facilities/{id}/verify | admin |
| PATCH | /api/facilities/{id}/unverify | admin |
| DELETE | /api/facilities/{id} | admin |
| GET | /health | everyone |
| GET | /dev/token?role=admin | testing only (app.dev-tokens) |

Login: send `Authorization: Bearer <token>`. The token must be signed (HS256) with the shared
secret and contain `id` and `role` (public, technician, collector, facility, admin).
