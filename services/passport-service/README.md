# passport-service
Owner: Person 8
Purpose: Append-only diary of events per device
Database: `passport_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
