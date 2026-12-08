\connect collection_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE pickup_jobs (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id        UUID NOT NULL,
  requester_id     UUID NOT NULL,
  area             VARCHAR(120) NOT NULL,
  preferred_date   DATE,
  notes            VARCHAR(500),
  collector_id     UUID,                           -- assigned collector (user id)
  drop_facility_id UUID,                           -- facility-service id
  status           VARCHAR(20) NOT NULL DEFAULT 'REQUESTED'
                   CHECK (status IN ('REQUESTED','ASSIGNED','PICKED_UP','DELIVERED','CANCELLED')),
  created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_jobs_status ON pickup_jobs(status);
CREATE INDEX idx_jobs_area   ON pickup_jobs(area);

-- Every change of hands = one custody record (who gave, who received, when)
CREATE TABLE custody_records (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  job_id           UUID NOT NULL REFERENCES pickup_jobs(id) ON DELETE CASCADE,
  device_id        UUID NOT NULL,
  from_party_id    UUID NOT NULL,                  -- user id
  to_party_id      UUID,                           -- user id (collector) ...
  to_facility_id   UUID,                           -- ... or facility id
  handed_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (to_party_id IS NOT NULL OR to_facility_id IS NOT NULL)
);

-- Seed: Dell laptop (Story 1) already delivered, HP laptop requested, dead phone assigned
INSERT INTO pickup_jobs (id,device_id,requester_id,area,preferred_date,collector_id,drop_facility_id,status) VALUES
 ('40000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a2','Negombo','2026-12-08','00000000-0000-0000-0000-0000000000a3','70000000-0000-0000-0000-000000000003','DELIVERED'),
 ('40000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000003','00000000-0000-0000-0000-0000000000a2','Negombo','2026-12-09',NULL,NULL,'REQUESTED'),
 ('40000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000004','00000000-0000-0000-0000-0000000000a6','Colombo','2026-12-09','00000000-0000-0000-0000-0000000000a3','70000000-0000-0000-0000-000000000003','ASSIGNED');
INSERT INTO custody_records (job_id,device_id,from_party_id,to_party_id,to_facility_id) VALUES
 ('40000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a2','00000000-0000-0000-0000-0000000000a3',NULL),
 ('40000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a3',NULL,'70000000-0000-0000-0000-000000000003');
