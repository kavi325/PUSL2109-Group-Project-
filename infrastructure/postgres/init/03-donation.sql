\connect donation_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE donation_listings (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id   UUID NOT NULL,                       -- from device-service
  donor_id    UUID NOT NULL,
  description VARCHAR(1000),
  pickup_area VARCHAR(120),
  status      VARCHAR(20) NOT NULL DEFAULT 'OPEN'
              CHECK (status IN ('OPEN','REQUESTED','APPROVED','HANDED_OVER','CANCELLED')),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- one active listing per device
CREATE UNIQUE INDEX uq_listing_active_device ON donation_listings(device_id)
  WHERE status IN ('OPEN','REQUESTED','APPROVED');

CREATE TABLE donation_requests (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  listing_id    UUID NOT NULL REFERENCES donation_listings(id) ON DELETE CASCADE,
  requester_id  UUID NOT NULL,
  message       VARCHAR(500),
  status        VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED')),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (listing_id, requester_id)                -- same person cannot request twice
);
-- only ONE approved request per listing ("already taken" rule)
CREATE UNIQUE INDEX uq_one_approved_request ON donation_requests(listing_id) WHERE status = 'APPROVED';

-- Seed: Story 2 (Samsung phone) + two extra open listings
INSERT INTO donation_listings (id,device_id,donor_id,description,pickup_area,status) VALUES
 ('20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-0000000000a2','Working Samsung phone, free to a student.','Negombo','OPEN'),
 ('20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000005','00000000-0000-0000-0000-0000000000a6','Tablet with loose charging port, fine with a dock.','Colombo','OPEN');
