\connect repair_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE technicians (
  id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id    UUID NOT NULL UNIQUE,                 -- auth-service user
  name       VARCHAR(120) NOT NULL,
  skill      VARCHAR(20) NOT NULL CHECK (skill IN ('PHONES','LAPTOPS','BOTH')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE assessments (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id      UUID NOT NULL,
  technician_id  UUID NOT NULL REFERENCES technicians(id),
  faults_found   VARCHAR(1000) NOT NULL,
  repairable     BOOLEAN NOT NULL,                 -- "can it be fixed?"
  estimated_cost NUMERIC(10,2) CHECK (estimated_cost >= 0),  -- rough estimate only, NOT a payment
  decision       VARCHAR(20) NOT NULL CHECK (decision IN ('REPAIR','REFURBISH','DONATE','HARVEST_PARTS','RECYCLE')),
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  -- a device that cannot be repaired cannot be routed to REPAIR/REFURBISH
  CHECK (repairable OR decision NOT IN ('REPAIR','REFURBISH'))
);
CREATE INDEX idx_assess_device ON assessments(device_id);

CREATE TABLE repair_jobs (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  assessment_id   UUID NOT NULL REFERENCES assessments(id),
  device_id       UUID NOT NULL,
  technician_id   UUID NOT NULL REFERENCES technicians(id),
  status          VARCHAR(30) NOT NULL DEFAULT 'WAITING_FOR_CHECK'
                  CHECK (status IN ('WAITING_FOR_CHECK','CHECKED','IN_REPAIR','COMPLETED','CANNOT_BE_REPAIRED')),
  work_done       VARCHAR(1000),
  final_condition VARCHAR(20) CHECK (final_condition IN ('WORKING','MINOR_FAULT','DAMAGED','DEAD')),
  started_at      TIMESTAMPTZ,
  finished_at     TIMESTAMPTZ
);

-- Seed
INSERT INTO technicians (id,user_id,name,skill) VALUES
 ('50000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a4','Tharindu Technician','BOTH');
INSERT INTO assessments (id,device_id,technician_id,faults_found,repairable,estimated_cost,decision) VALUES
 ('51000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','50000000-0000-0000-0000-000000000001','Main board dead. RAM, SSD, keyboard tested working.',false,0,'HARVEST_PARTS'),
 ('51000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000003','50000000-0000-0000-0000-000000000001','Battery worn out, 2 keys broken, everything else healthy.',true,4500,'REPAIR'),
 ('51000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000004','50000000-0000-0000-0000-000000000001','Will not power on. Screen and housing good.',false,0,'HARVEST_PARTS');
INSERT INTO repair_jobs (assessment_id,device_id,technician_id,status) VALUES
 ('51000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000003','50000000-0000-0000-0000-000000000001','CHECKED');
