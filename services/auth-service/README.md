# auth-service
Owner: Person 10
Purpose: Register, login, JWT token, roles, profile
Database: `auth_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
