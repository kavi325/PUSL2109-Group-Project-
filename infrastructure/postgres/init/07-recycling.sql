\connect recycling_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE recycling_records (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id    UUID NOT NULL UNIQUE,               -- UNIQUE = same device cannot be recycled twice
  facility_id  UUID NOT NULL,                      -- facility-service id
  status       VARCHAR(20) NOT NULL DEFAULT 'RECEIVED' CHECK (status IN ('RECEIVED','PROCESSING','PROCESSED')),
  received_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  processed_at TIMESTAMPTZ,
  notes        VARCHAR(500)
);
CREATE INDEX idx_recycling_facility ON recycling_records(facility_id);

CREATE TABLE material_results (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  record_id         UUID NOT NULL REFERENCES recycling_records(id) ON DELETE CASCADE,
  material          VARCHAR(20) NOT NULL CHECK (material IN ('METALS','PLASTICS','GLASS','CIRCUIT_BOARDS','BATTERIES','OTHER')),
  received_kg       NUMERIC(10,3) NOT NULL CHECK (received_kg >= 0),
  recovered_kg      NUMERIC(10,3) NOT NULL CHECK (recovered_kg >= 0),
  authorised_handler VARCHAR(200),                 -- REQUIRED for batteries (see CHECK below)
  UNIQUE (record_id, material),
  CHECK (recovered_kg <= received_kg),             -- recovered can never exceed received
  CHECK (material <> 'BATTERIES' OR authorised_handler IS NOT NULL)  -- batteries -> authorised handler only
);

-- Seed: remains of the Dell laptop (Story 1), fully processed
INSERT INTO recycling_records (id,device_id,facility_id,status,processed_at,notes) VALUES
 ('60000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','70000000-0000-0000-0000-000000000004','PROCESSED',now(),'Dead main board and empty shell.');
INSERT INTO material_results (record_id,material,received_kg,recovered_kg,authorised_handler) VALUES
 ('60000000-0000-0000-0000-000000000001','METALS',0.600,0.540,NULL),
 ('60000000-0000-0000-0000-000000000001','PLASTICS',0.450,0.300,NULL),
 ('60000000-0000-0000-0000-000000000001','GLASS',0.050,0.040,NULL),
 ('60000000-0000-0000-0000-000000000001','CIRCUIT_BOARDS',0.250,0.200,NULL),
 ('60000000-0000-0000-0000-000000000001','BATTERIES',0.350,0.000,'Authorised Battery Handler (demo)');
