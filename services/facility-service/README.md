# facility-service
Owner: Person 7
Purpose: Facility directory and admin verification
Port: 8087 (API gateway route: `/api/v1/facilities/**`)
Database: MySQL `facility_db` (this service only - never read another service's DB)
Create it once: `CREATE DATABASE facility_db;` then set the password in `application.properties`.
Layers: controller (actions) -> service (rules) -> repository (saving) -> entity (tables)
Run: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`)

Rule: a new facility starts as PENDING. Only a PENDING facility can be marked VERIFIED.
Statuses: PENDING, VERIFIED, REJECTED. Types: COLLECTION_POINT, REPAIR_SHOP, RECOVERY_CENTRE, RECYCLING_FACILITY.
Page: `simple-frontend/facility.html`. Postman: `documentation/postman/CircularLoop-Facility.postman_collection.json`.
