# Person 3: Component Exchange Service — Report Notes

## 1. Service Purpose
The **Component Exchange Service** (`component-service`, port `8083`, MySQL database `component_db`) manages reusable spare parts harvested from electronic devices. It allows technicians and users to list spare parts, search and filter available inventory, and safely reserve tested working parts for repairs. It also notifies the Passport Service (`http://localhost:8088/api/v1/passports`) when parts are listed (`PART_LISTED`) or reserved/transferred (`PART_TRANSFERRED`).

## 2. `Component` Entity Fields
Mapped to the `components` table in `component_db`:
- `id` (`Integer`, auto-increment primary key)
- `deviceId` (`Integer`, ID of the source device)
- `partName` (`String`, e.g., `16GB DDR4 RAM`)
- `partType` (`String`, e.g., `RAM`, `STORAGE`, `SCREEN`, `BATTERY`, `KEYBOARD`, `HOUSING`)
- `testStatus` (`String`, e.g., `TESTED_WORKING`, `UNTESTED`, `DAMAGED`)
- `availability` (`String`, e.g., `AVAILABLE`, `RESERVED`)

## 3. REST Endpoints (`/api/v1/components`)
- `POST /api/v1/components` — Create a new spare part (`201 Created`)
- `GET /api/v1/components/{id}` — Get a single part by ID (`200 OK` or `404 Not Found`)
- `GET /api/v1/components` — List parts with optional `partName` search, `availability` filter, and pagination/sorting (`?page=0&size=5&sortBy=id&dir=asc`) (`200 OK`)
- `PUT /api/v1/components/{id}` — Update an existing part (`200 OK` or `404 Not Found`)
- `DELETE /api/v1/components/{id}` — Delete a part (`204 No Content` or `404 Not Found`)
- `POST /api/v1/components/{id}/reserve` — Reserve a part (`200 OK` or `400 Bad Request`)

## 4. Business Rule
- A component can only be reserved if its `availability` is `AVAILABLE` **and** its `testStatus` is `TESTED_WORKING`.
- When valid, `availability` is updated to `RESERVED` and a `PART_TRANSFERRED` event is sent to the Passport Service.
- Otherwise, the service throws `InvalidOperationException` and returns `400 Bad Request` with a clear error message.

## 5. OOP Concepts Applied
- **Encapsulation**: `Component` keeps all fields `private` and exposes controlled access through public getters and setters; `ComponentService` hides validation and reservation rules behind public service methods.
- **Inheritance**: `ComponentRepo` extends `JpaRepository<Component, Integer>`, inheriting standard CRUD, pagination, and sorting methods. `ResourceNotFoundException` and `InvalidOperationException` extend `RuntimeException`.
- **Abstraction**: `ComponentRepo` defines high-level query methods without exposing SQL, and `PassportClient` abstracts cross-service HTTP communication behind `sendPassportEvent(...)`.
- **Polymorphism**: `GlobalExceptionHandler` handles different exception types (`ResourceNotFoundException`, `InvalidOperationException`, `MethodArgumentNotValidException`) through `@ExceptionHandler` methods that return a uniform `ResponseEntity` error structure.

## 6. Test Checklist
- [ ] Start MySQL 8 and verify `component_db` is created on startup.
- [ ] Run `component-service` on port `8083` and confirm 6 seed rows are inserted when the table is empty.
- [ ] Verify `GET /api/v1/components?page=0&size=5` returns 5 items and `page=1&size=5` returns 1 item.
- [ ] Test `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, search by `partName`, and filter by `availability` using `component-exchange.postman_collection.json`.
- [ ] Verify reserving an `AVAILABLE` + `TESTED_WORKING` part returns `200 OK` and sets `availability` to `RESERVED`.
- [ ] Verify reserving an `UNTESTED` or already `RESERVED` part returns `400 Bad Request`.
- [ ] Open `frontend/components.html` in a browser and verify listing, pagination, adding, and reserving work end-to-end.
