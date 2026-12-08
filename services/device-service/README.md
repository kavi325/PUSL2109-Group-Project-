# device-service
Owner: Person 1
Purpose: Device registry + status (only this service changes device status)
Database: `device_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
