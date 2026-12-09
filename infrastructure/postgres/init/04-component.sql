\connect component_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE parts (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  source_device_id UUID NOT NULL,                  -- the device the part came from (traceability!)
  listed_by        UUID NOT NULL,
  part_type        VARCHAR(20) NOT NULL CHECK (part_type IN ('RAM','STORAGE','SCREEN','BATTERY','KEYBOARD','HOUSING','OTHER')),
  description      VARCHAR(500),
  fits_models      VARCHAR(500),                   -- e.g. "Dell Latitude 5490, 5480"
  test_result      VARCHAR(20) NOT NULL DEFAULT 'UNTESTED' CHECK (test_result IN ('UNTESTED','TESTED_WORKING','DAMAGED')),
  availability     VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (availability IN ('AVAILABLE','RESERVED','TRANSFERRED')),
  created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_parts_type ON parts(part_type);
CREATE INDEX idx_parts_source ON parts(source_device_id);

CREATE TABLE part_requests (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  part_id      UUID NOT NULL REFERENCES parts(id) ON DELETE CASCADE,
  requester_id UUID NOT NULL,
  message      VARCHAR(500),
  status       VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED','COMPLETED')),
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (part_id, requester_id)
);
CREATE UNIQUE INDEX uq_one_active_request ON part_requests(part_id) WHERE status IN ('APPROVED','COMPLETED');

-- Seed: Story 1 parts (Dell) and Story 4 part (phone screen)
INSERT INTO parts (id,source_device_id,listed_by,part_type,description,fits_models,test_result,availability) VALUES
 ('30000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a5','RAM','8GB DDR4 SODIMM','Dell Latitude 5490, 5480','TESTED_WORKING','AVAILABLE'),
 ('30000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a5','STORAGE','256GB SATA SSD','Dell Latitude 5490, Most 2.5in laptops','TESTED_WORKING','AVAILABLE'),
 ('30000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a5','KEYBOARD','Full keyboard, all keys work','Dell Latitude 5490','TESTED_WORKING','AVAILABLE'),
 ('30000000-0000-0000-0000-000000000004','10000000-0000-0000-0000-000000000004','00000000-0000-0000-0000-0000000000a5','SCREEN','Unbroken AMOLED screen','Samsung Galaxy J7','TESTED_WORKING','AVAILABLE'),
 ('30000000-0000-0000-0000-000000000005','10000000-0000-0000-0000-000000000003','00000000-0000-0000-0000-0000000000a2','BATTERY','Old battery, unknown health','HP Pavilion 15','UNTESTED','AVAILABLE');
