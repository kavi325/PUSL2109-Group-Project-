# donation-service
Owner: Person 2
Purpose: Donation listings, requests, approve/reject, handover
Database: `donation_db` (this service only - never read another service's DB)
Schema + seed data: `infrastructure/postgres/init/`
Layers: controller (actions) -> service (rules) -> repository (saving) -> model (tables)
