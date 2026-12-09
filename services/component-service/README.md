# component-service
Owner: Person 3
Purpose: Spare parts exchange: list, search, request, transfer
Database: `component_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
