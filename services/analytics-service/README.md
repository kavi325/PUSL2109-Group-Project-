# analytics-service
Owner: Person 9
Purpose: Totals, rates, snapshots for dashboard
Database: `analytics_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
