# collection-service
Owner: Person 4
Purpose: Pickup jobs and custody records
Database: `collection_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
