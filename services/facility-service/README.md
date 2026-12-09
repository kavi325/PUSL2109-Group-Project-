# facility-service
Owner: Person 7
Purpose: Facility directory and admin verification
Database: `facility_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
