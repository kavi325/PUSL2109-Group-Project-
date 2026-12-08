# recycling-service
Owner: Person 6
Purpose: Recycling intake and material results
Database: `recycling_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
