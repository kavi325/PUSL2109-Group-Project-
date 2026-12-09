# repair-service
Owner: Person 5
Purpose: Technicians, assessments, routing decision, repair jobs
Database: `repair_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
